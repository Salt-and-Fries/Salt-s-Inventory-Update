"""Prepare a normal Fabric client for the remaining-UI screenshot audit.

Only the disposable observation mod is mapped from named to intermediary.
Minecraft, Core, Fabric API and audited upstream JARs retain their original
release bytes. No account credentials are read; the local test world uses an
offline test identity. Preparation does not open a game window.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
CACHE = ROOT / "build/remaining-ui-audit/production-cache"
GRADLE = Path.home() / ".gradle/caches/modules-2/files-2.1"
MC_CACHE = Path.home() / ".gradle/caches/fabric-loom/1.20.1"
JAVA = Path("C:/Program Files/Microsoft/jdk-21.0.10.7-hotspot/bin/java.exe")
HEADERS = {"User-Agent":"SIU-Local-UI-Audit/1.0 (https://github.com/Salt-and-Fries/Salt-s-Inventory-Update)"}


def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def digest(path, algorithm="sha256"):
    return hashlib.new(algorithm, path.read_bytes()).hexdigest()


def fetch(url, path, expected=None, algorithm="sha1"):
    if path.exists() and (not expected or digest(path,algorithm)==expected):
        return path
    path.parent.mkdir(parents=True,exist_ok=True)
    with urllib.request.urlopen(urllib.request.Request(url,headers=HEADERS),timeout=60) as response:
        data=response.read()
    if expected and hashlib.new(algorithm,data).hexdigest()!=expected:
        raise ValueError("Official download checksum mismatch: "+url)
    path.write_bytes(data)
    return path


def coordinate_path(name):
    group,artifact,version,*classifier=name.split(":")
    suffix="-"+classifier[0] if classifier else ""
    return "/".join([group.replace(".","/"),artifact,version,artifact+"-"+version+suffix+".jar"])


def library(record, fabric=False):
    artifact=record if fabric else record["downloads"]["artifact"]
    relative=coordinate_path(record["name"]) if fabric else artifact["path"]
    target=CACHE/"libraries"/relative
    expected=artifact.get("sha1")
    if target.exists() and (not expected or digest(target,"sha1")==expected):
        return target
    group,name,version,*_=record["name"].split(":")
    for existing in (GRADLE/group/name/version).glob("*/"+Path(relative).name):
        if not expected or digest(existing,"sha1")==expected:
            target.parent.mkdir(parents=True,exist_ok=True)
            shutil.copy2(existing,target)
            return target
    url=record["url"].rstrip("/")+"/"+relative if fabric else artifact["url"]
    return fetch(url,target,expected)


def allowed(record):
    value=not bool(record.get("rules"))
    for rule in record.get("rules",[]):
        system=rule.get("os",{})
        matches=(not system.get("name") or system["name"]=="windows")
        matches=matches and (not system.get("arch") or system["arch"] in ("amd64","x86_64"))
        if rule.get("features"):
            matches=False
        if matches:
            value=rule["action"]=="allow"
    return value and not re.search(r"natives-(?:linux|macos|osx|windows-arm64|windows-x86)",record["name"])


def java_argument(value):
    return '"'+str(value).replace("\\","/").replace('"','\\"')+'"'


EXTRA_JAVA = r'''
    static String auditBrowser="";
    static boolean visualAudit;
    static Object nativeSearch(){
        try{return switch(auditBrowser){
            case "emi"->Class.forName("dev.emi.emi.screen.EmiScreenManager").getField("search").get(null);
            case "rei"->coreCall(coreCall(Class.forName("me.shedaniel.rei.api.client.REIRuntime"),"getInstance"),"getSearchTextField");
            case "jei"->field(coreCall(field(coreCall(coreClass("api.client.recipebrowser.RecipeBrowserBridge"),"access"),"runtime"),"getIngredientListOverlay"),"searchField");
            default->throw new IllegalArgumentException("Choose a native recipe browser");
        };}catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}
    }
    static boolean coreMode(){return Boolean.parseBoolean(System.getenv("SIU_AUDIT_CORE"));}
    static void configureCore(){
        if(!coreMode())return;
        try{Class.forName("com.salts_inventory_update.client.SaltsInventoryConfig").getMethod("update",java.util.function.Consumer.class).invoke(null,(java.util.function.Consumer<Object>)config->{
            try{var seen=config.getClass().getField("hasSeenInstructionsWindow");seen.setBoolean(config,true);
                config.getClass().getField("enableMod").setBoolean(config,true);
                ((java.util.Collection<?>)config.getClass().getField("forcedContainerWindows").get(config)).clear();
            }catch(Exception error){throw new IllegalStateException(error);}
        });}catch(Exception error){throw new IllegalStateException(error);}
    }
    static Class<?> coreClass(String name){
        try{return Class.forName("com.salts_inventory_update."+(name.contains(".")?name:"client."+name));}
        catch(ClassNotFoundException failure){throw new IllegalStateException(failure);}
    }
    static Class<?> coreClassExternal(String name){
        try{return Class.forName(name);}catch(ClassNotFoundException failure){throw new IllegalStateException(failure);}
    }
    static Object coreCall(Object owner,String name,Object...args){
        Class<?> type=owner instanceof Class<?> cls?cls:owner.getClass();
        for(;type!=null;type=type.getSuperclass())for(Method method:type.getDeclaredMethods())if(method.getName().equals(name)&&method.getParameterCount()==args.length){
            try{method.setAccessible(true);return method.invoke(owner instanceof Class<?>?null:owner,args);}
            catch(IllegalArgumentException ignored){}catch(Exception error){throw new IllegalStateException(error);}
        }throw new IllegalArgumentException(name);
    }
    static void closeCore(){
        if(!coreMode())return;
        try{coreCall(Class.forName("com.salts_inventory_update.client.InventoryDesktopScreen"),"permanentlyCloseAllOpenWindows",mc);}
        catch(Exception error){throw new IllegalStateException(error);}
    }
    static Field auditField(Class<?> owner,String name)throws NoSuchFieldException{
        try{return owner.getDeclaredField(name);}catch(NoSuchFieldException original){
            String intermediary=switch(name){
                case "leftPos"->"field_2776";case "topPos"->"field_2800";
                case "imageWidth"->"field_2792";case "imageHeight"->"field_2779";
                default->name;
            };
            if(intermediary.equals(name))throw original;
            return owner.getDeclaredField(intermediary);
        }
    }
    static Map<String,Object> coreState(){
        var out=new LinkedHashMap<String,Object>();out.put("screen",mc.screen==null?"none":mc.screen.getClass().getName());
        out.put("guiWidth",mc.getWindow().getGuiScaledWidth());out.put("guiHeight",mc.getWindow().getGuiScaledHeight());
        out.put("worldLoaded",mc.player!=null&&mc.level!=null);
        if(mc.player!=null){out.put("selected",mc.player.getInventory().selected);out.put("held",mc.player.getMainHandItem().save(new net.minecraft.nbt.CompoundTag()).toString());out.put("usingItem",mc.player.isUsingItem());out.put("particles",mc.particleEngine.countParticles());}
        if(mc.player!=null)try{var levels=new ArrayList<Object>();for(int i=0;i<5;i++)levels.add(coreCall(mc.player.getFoodData(),"getNutritionLevel",i));out.put("nutritionLevels",levels);}catch(Exception absent){}
        out.put("maximized",coreCall(coreClass("NativeContainerView"),"isActive",mc));
        try{var activeField=coreClass("NativeContainerView").getDeclaredField("active");activeField.setAccessible(true);Object nativeView=activeField.get(null);out.put("nativeViewSaved",nativeView!=null);
            if(nativeView!=null)out.put("nativeViewRoot",field(nativeView,"screen").getClass().getName());
        }catch(Exception absent){}
        if(mc.player!=null)out.put("activeMenu",Map.of("id",mc.player.containerMenu.containerId,"inventory",mc.player.containerMenu==mc.player.inventoryMenu,"carried",mc.player.containerMenu.getCarried().save(new net.minecraft.nbt.CompoundTag()).toString()));
        if(mc.player!=null){var craft=new ArrayList<Object>();for(int i=0;i<5;i++)craft.add(mc.player.inventoryMenu.getSlot(i).getItem().save(new net.minecraft.nbt.CompoundTag()).toString());out.put("playerCrafting",craft);}
        if(visualAudit && mc.player!=null){
            var inventory=new ArrayList<Object>();for(int i=0;i<mc.player.getInventory().getContainerSize();i++)inventory.add(Map.of("index",i,"item",mc.player.getInventory().getItem(i).save(new net.minecraft.nbt.CompoundTag()).toString()));out.put("physicalInventory",inventory);
            try{Class<?> smooth=Class.forName("dev.shwg.smoothswapping.SmoothSwapping");var swaps=(Map<?,?>)smooth.getField("swaps").get(null);var groups=new LinkedHashMap<String,Object>();for(var e:swaps.entrySet())groups.put(e.getKey().toString(),((List<?>)e.getValue()).stream().map(v->v.getClass().getSimpleName()).toList());
                var cached=new ArrayList<Object>();for(Object item:(List<?>)smooth.getField("currentStacks").get(null)){ItemStack stack=(ItemStack)item;cached.add(Map.of("hash",stack.hashCode(),"item",stack.save(new net.minecraft.nbt.CompoundTag()).toString()));}out.put("smoothSwapping",Map.of("swaps",groups,"currentStacks",cached));
            }catch(Exception absent){}
        }
        if(mc.screen!=null && !mc.screen.getClass().getName().equals("com.salts_inventory_update.client.InventoryDesktopScreen")){
            try{int x,y,w,h;Object screen=mc.screen;
                if(screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>){x=((Number)field(screen,"leftPos")).intValue();y=((Number)field(screen,"topPos")).intValue();w=((Number)field(screen,"imageWidth")).intValue();h=((Number)field(screen,"imageHeight")).intValue();}
                else {try{x=((Number)field(screen,"x")).intValue();y=((Number)field(screen,"y")).intValue();}catch(Exception absent){x=((Number)field(screen,"left")).intValue();y=((Number)field(screen,"top")).intValue();}try{w=((Number)field(screen,"backgroundWidth")).intValue();h=((Number)field(screen,"backgroundHeight")).intValue();}catch(Exception absent){w=176;h=142;}}
                out.put("nativeBounds",Map.of("x",x,"y",y,"width",w,"height",h));
                if(visualAudit && mc.screen instanceof AbstractContainerScreen<?> container){var cells=new ArrayList<Object>();AbstractContainerMenu menu=container.getMenu();for(var slot:menu.slots)if(slot.isActive())cells.add(Map.of("slot",menu.slots.indexOf(slot),"x",x+slot.x,"y",y+slot.y,"physical",slot.getContainerSlot(),"player",slot.container instanceof Inventory,"item",slot.getItem().save(new net.minecraft.nbt.CompoundTag()).toString(),"top",true,"ghost",slot.getNoItemIcon()!=null));out.put("nativeCells",cells);out.put("nativeMenuId",menu.containerId);}
            }catch(Exception absent){}
            var widgets=new ArrayList<Object>();for(var child:mc.screen.children())if(child instanceof net.minecraft.client.gui.components.AbstractWidget w){var row=new LinkedHashMap<String,Object>();row.put("x",w.getX());row.put("y",w.getY());row.put("width",w.getWidth());row.put("height",w.getHeight());row.put("label",w.getMessage().getString());if(w instanceof net.minecraft.client.gui.components.EditBox edit)row.put("text",edit.getValue());widgets.add(row);}out.put("nativeWidgets",widgets);
        }
        // Released Core builds predating this additive API remain usable for comparison runs.
        Class<?> browserBridge=coreClass("api.client.recipebrowser.RecipeBrowserBridge");
        boolean focusApi=Arrays.stream(browserBridge.getMethods()).anyMatch(m->m.getName().equals("isNativeTextInputActive"));
        out.put("nativeTextFocus",focusApi&&Boolean.TRUE.equals(coreCall(browserBridge,"isNativeTextInputActive")));
        if(!auditBrowser.isBlank()){
            Object search=nativeSearch();
            out.put("nativeSearchText",search instanceof net.minecraft.client.gui.components.EditBox edit?edit.getValue():coreCall(search,"getText"));
        }
        out.put("siu_loaded",true);var windows=new ArrayList<Map<String,Object>>();
        try{Object desktop=coreCall(Class.forName("com.salts_inventory_update.client.InventoryDesktopScreen"),"current",mc);
            var workspace=new ArrayList<Object>();
            if(desktop!=null)for(Object window:(List<?>)field(desktop,"windows")){
                var info=new LinkedHashMap<String,Object>();info.put("kind",field(window,"kind").toString());info.put("name",coreCall(window,"debugName"));
                info.put("instance",String.valueOf(field(window,"apiInstanceId")));
                int wx=((Number)field(window,"x")).intValue(),wy=((Number)field(window,"y")).intValue(),ww=((Number)field(window,"width")).intValue();
                info.put("bounds",Map.of("x",wx,"y",wy,"width",ww,"height",field(window,"height")));
                if(visualAudit){
                    Object optional=coreCall(coreClass("api.client.desktop.DesktopClientApi"),"currentWorkspace");Object slotWorkspace=((Optional<?>)optional).orElse(null);
                    AbstractContainerMenu menu=(AbstractContainerMenu)coreCall(window,"containerMenu");if(menu==null)menu=mc.player.inventoryMenu;
                    info.put("menu",menu.getClass().getName());info.put("menuId",menu.containerId);
                    var cells=new ArrayList<Object>();if(slotWorkspace!=null)for(Object hit:(List<?>)coreCall(slotWorkspace,"visibleSlots",field(window,"apiInstanceId"))){
                        int id=((Number)coreCall(hit,"menuSlotId")).intValue();if(id<0||id>=menu.slots.size())continue;
                        int x=((Number)coreCall(hit,"x")).intValue(),y=((Number)coreCall(hit,"y")).intValue();var slot=menu.getSlot(id);
                        cells.add(Map.of("slot",id,"x",x,"y",y,"player",slot.container instanceof Inventory,"physical",slot.getContainerSlot(),"container",slot.container.getClass().getName(),"item",slot.getItem().save(new net.minecraft.nbt.CompoundTag()).toString(),"top",coreCall(desktop,"windowAt",(double)x+8,(double)y+8)==window,"ghost",slot.getNoItemIcon()!=null));
                    }info.put("visibleCells",cells);
                    if(field(window,"kind").toString().equals("JEI"))try{info.put("search",Map.of("x",coreCall(desktop,"jeiSearchX",window),"y",coreCall(desktop,"jeiSearchY",window),"width",coreCall(desktop,"jeiSearchWidth",window),"height",14));info.put("browserMode",field(window,"jeiMode").toString());}catch(Exception absent){}
                }
                try{info.put("recipeBookVisible",coreCall(desktop,"visibleRecipeBook",window)!=null);}catch(Exception absent){}
                if(field(window,"kind").toString().equals("CHARACTER"))try{
                    Object rect=coreCall(desktop,"recipeBookButtonRect",window);
                    info.put("recipeBookInitialized",field(window,"recipeBook")!=null);
                    info.put("apiDefinition",String.valueOf(field(window,"apiDefinition")));
                    if(rect!=null){int rx=((Number)coreCall(rect,"x")).intValue()+10,ry=((Number)coreCall(rect,"y")).intValue()+9;
                        info.put("recipeBookTarget",Map.of("x",rx,"y",ry,"owned",coreCall(desktop,"builtinOwnsPoint",window,(double)rx,(double)ry),"hit",coreCall(desktop,"recipeBookButtonContains",window,(double)rx,(double)ry)));
                    }
                }catch(Exception absent){}
                for(String key:List.of("locked","pinMode","focused","persistentHidden"))try{info.put(key,String.valueOf(field(window,key)));}catch(Exception ignored){}
                int controlY=wy+9;
                try{Object chrome=field(window,"apiChrome");controlY=wy+((Number)coreCall(chrome,"controlTopInset")).intValue()+((Number)coreCall(chrome,"controlHeight")).intValue()/2;}catch(Exception ignored){}
                var controls=new LinkedHashMap<String,Object>();for(int px=wx;px<wx+ww;px++){
                    Object control=coreCall(desktop,"titleBarControlAt",window,(double)px,(double)controlY);
                    if(control!=null)controls.putIfAbsent(control.toString(),Map.of("x",px+1,"y",controlY));
                }info.put("controls",controls);
                if(field(window,"kind").toString().equals("CHARACTER")){
                    int cx=((Number)coreCall(desktop,"characterContentX",window)).intValue(),cy=((Number)coreCall(desktop,"characterContentY",window)).intValue();
                    info.put("contentOrigin",Map.of("x",cx,"y",cy));
                    var pages=new ArrayList<Object>();
                    for(Object attachment:(List<?>)field(window,"builtinAttachments")){
                        var row=new LinkedHashMap<String,Object>();row.put("type",attachment.getClass().getName());
                        try{Object page=field(attachment,"page");row.put("page",page==null?"inventory":page.getClass().getName());
                            if(page instanceof net.minecraft.client.gui.screens.Screen nativePage){
                                double pageScale=((Number)coreCall(attachment,"scale")).doubleValue();row.put("scale",pageScale);
                                var widgets=new ArrayList<Object>();for(var child:nativePage.children())if(child instanceof net.minecraft.client.gui.components.AbstractWidget w){
                                    var data=new LinkedHashMap<String,Object>();data.put("type",w.getClass().getName());data.put("label",w.getMessage().getString());data.put("x",cx+4+w.getX()*pageScale);data.put("y",cy+4+w.getY()*pageScale);data.put("width",w.getWidth()*pageScale);data.put("height",w.getHeight()*pageScale);data.put("active",w.active);data.put("visible",w.visible);if(w instanceof net.minecraft.client.gui.components.EditBox edit)data.put("text",edit.getValue());widgets.add(data);
                                }row.put("widgets",widgets);
                            }
                        }catch(Exception absent){}pages.add(row);
                    }info.put("builtinPages",pages);
                    var cells=new ArrayList<Object>();AbstractContainerMenu menu=(AbstractContainerMenu)coreCall(desktop,"playerMenu");
                    for(var cell:menu.slots)if(cell.getContainerSlot()==41||cell.getContainerSlot()==42)cells.add(Map.of("physical",cell.getContainerSlot(),"menuSlot",menu.slots.indexOf(cell),"type",cell.getClass().getName(),"item",cell.getItem().save(new net.minecraft.nbt.CompoundTag()).toString()));
                    info.put("equipmentCells",cells);
                }
                if(field(window,"kind").toString().equals("INVENTORY")){
                    var cells=new ArrayList<Object>();var inventorySlots=(List<net.minecraft.world.inventory.Slot>)coreCall(desktop,"mainInventorySlots");
                    Object layout=coreCall(desktop,"storageLayout",window,coreCall(desktop,"inventoryVirtualSlotCount"));
                    int columns=((Number)coreCall(layout,"columns")).intValue(),rows=((Number)coreCall(layout,"visibleRows")).intValue(),scroll=((Number)field(window,"scrollRow")).intValue();
                    int cx=((Number)coreCall(window,"contentX")).intValue(),cy=((Number)coreCall(window,"contentY")).intValue();
                    for(int row=0;row<rows;row++)for(int col=0;col<columns;col++){
                        int index=scroll*columns+row*columns+col;if(index>=inventorySlots.size())continue;
                        var cell=inventorySlots.get(index);cells.add(Map.of("inventorySlot",cell.getContainerSlot(),"x",cx+col*18+8,"y",cy+row*18+8,"item",cell.getItem().save(new net.minecraft.nbt.CompoundTag()).toString()));
                    }info.put("inventoryCells",cells);
                }workspace.add(info);
            }out.put("workspaceWindows",workspace);
            if(desktop!=null){Object layout=coreCall(desktop,"detachedHudLayout");out.put("hudSlots",coreCall(layout,"slots"));
                out.put("carried",((ItemStack)field(desktop,"sharedCarried")).save(new net.minecraft.nbt.CompoundTag()).toString());}
            if(desktop!=null)for(Object window:(List<?>)field(desktop,"windows")){
                if(!field(window,"kind").toString().equals("CONTAINER"))continue;
                var row=new LinkedHashMap<String,Object>();row.put("bounds",Map.of("x",field(window,"x"),"y",field(window,"y"),"width",field(window,"width"),"height",field(window,"height")));
                Object definition=field(window,"apiDefinition");row.put("definition",definition==null?"builtin":definition.getClass().getName());
                if(definition!=null)try{row.put("composition",G.toJsonTree(field(definition,"plan")));String templateName=field(definition,"template").getClass().getName();row.put("template",templateName);if(!templateName.contains("TravelersWindows"))row.put("templateState",G.toJsonTree(field(definition,"consumerState")));else row.put("backpackResult",String.valueOf(field(field(definition,"consumerState"),"result")));row.put("hostScrollX",field(definition,"scrollX"));row.put("hostScrollY",field(definition,"scrollY"));}catch(Exception ignored){}
                Object state=field(window,"apiState");if(state!=null){try{Object screen;try{screen=field(state,"screen");}catch(Exception absent){screen=field(state,"content");}row.put("nativeScreen",screen.getClass().getName());try{row.put("layout",field(state,"layout").toString());}catch(Exception absent){}
                    if(screen instanceof net.minecraft.client.gui.screens.Screen nativeScreen){
                        row.put("nativeBounds",Map.of("x",field(screen,"leftPos"),"y",field(screen,"topPos"),"width",field(screen,"imageWidth"),"height",field(screen,"imageHeight")));
                        var widgets=new ArrayList<Object>();auditWidgets(nativeScreen,widgets,0);row.put("nativeWidgets",widgets);
                        row.put("nativeValues",nativeValues(screen));
                    }
                    if(screen.getClass().getSimpleName().equals("GuiSculptorTrade")){Object owner=field(screen,"sculptor");row.put("nativeOwnerDesires",coreCall(owner,"getDesires").toString());row.put("nativeOwnerBlocked",coreCall(owner,"isTestObstructed"));row.put("nativeInput",((Container)field(screen,"inventory")).getItem(0).toString());}
                }catch(Exception ignored){}}
                Object raw=coreCall(window,"containerMenu");if(raw instanceof AbstractContainerMenu menu){
                    row.put("menu",menu.getClass().getName());try{row.put("menuId",BuiltInRegistries.MENU.getKey(menu.getType()).toString());}catch(Exception ignored){}
                    try{
                        Class<?> merchant=Class.forName("com.salts_inventory_update.api.desktop.DesktopMerchantAccess");
                        if(merchant.isInstance(menu)){
                            var data=new LinkedHashMap<String,Object>();
                            data.put("selected",field(window,"merchantSelectedTrade"));data.put("scroll",field(window,"merchantScroll"));
                            data.put("xp",coreCall(menu,"desktopXp"));data.put("futureXp",coreCall(menu,"desktopFutureXp"));data.put("level",coreCall(menu,"desktopLevel"));
                            var offers=new ArrayList<Object>();for(Object rawOffer:(List<?>)coreCall(menu,"desktopOffers")){
                                var offer=(net.minecraft.world.item.trading.MerchantOffer)rawOffer;
                                offers.add(Map.of("used",offer.getUses(),"outOfStock",offer.isOutOfStock()));
                            }data.put("offers",offers);row.put("merchant",data);
                        }
                    }catch(ClassNotFoundException absent){}catch(Exception error){row.put("merchantObserverError",error.toString());}
                    var slots=new ArrayList<Object>();for(int i=0;i<menu.slots.size();i++){var s=menu.getSlot(i);slots.add(Map.of("index",i,"x",s.x,"y",s.y,"player",s.container instanceof Inventory,"item",BuiltInRegistries.ITEM.getKey(s.getItem().getItem()).toString(),"count",s.getItem().getCount()));}row.put("slots",slots);
                }windows.add(row);
            }
        }catch(Exception error){out.put("observerError",error.toString());}
        out.put("allWindows",windows);out.put("sessions",windows.size());
        if(!windows.isEmpty()){var latest=windows.get(windows.size()-1);out.put("window",latest.get("bounds"));out.put("menu",latest.get("menu"));out.put("menuId",latest.get("menuId"));out.put("slots",latest.get("slots"));}
        else if(mc.screen instanceof AbstractContainerScreen<?> screen){out.put("menu",screen.getMenu().getClass().getName());try{out.put("menuId",BuiltInRegistries.MENU.getKey(screen.getMenu().getType()).toString());}catch(Exception ignored){}out.put("title",screen.getTitle().getString());out.put("bounds",Map.of("x",field(screen,"leftPos"),"y",field(screen,"topPos"),"width",field(screen,"imageWidth"),"height",field(screen,"imageHeight")));}
        return out;
    }
    static void auditWidgets(net.minecraft.client.gui.components.events.GuiEventListener owner,List<Object> widgets,int depth){
        if(depth>8)return;
        if(owner instanceof net.minecraft.client.gui.components.AbstractWidget w)widgets.add(Map.of("type",w.getClass().getName(),"message",w.getMessage().getString(),"active",w.active,"visible",w.visible,"x",w.getX(),"y",w.getY(),"width",w.getWidth(),"height",w.getHeight()));
        if(owner instanceof net.minecraft.client.gui.components.events.ContainerEventHandler parent)for(var child:parent.children())auditWidgets(child,widgets,depth+1);
    }
    static Map<String,Object> nativeValues(Object screen){
        var values=new LinkedHashMap<String,Object>();
        if(screen.getClass().getName().startsWith("net.favouriteless.enchanted.client.screens."))try{
            Object menu=((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)screen).getMenu();
            for(String name:List.of("getCurrentPower","getMaxPower","getRechargeMultiplier","getBurnProgress","getBurnDuration","getCookProgress","getCookDuration","getSpinProgress","getSpinDuration"))try{
                values.put(name,coreCall(menu,name));
            }catch(IllegalArgumentException absent){}
        }catch(Exception error){values.put("enchantedObserverError",error.toString());}
        if(screen.getClass().getName().startsWith("com.tiviacz.travelersbackpack.client.screens."))try{
            var s=(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)screen;Object menu=s.getMenu(),wrapper=coreCall(menu,"getWrapper");
            for(String key:List.of("BACKPACK_INV_END","TOOL_START","TOOL_END","UPGRADE_START","UPGRADE_END","CRAFTING_RESULT","CRAFTING_GRID_START","CRAFTING_GRID_END"))try{values.put(key,field(menu,key));}catch(Exception absent){}
            values.put("showTools",coreCall(wrapper,"showToolSlots"));values.put("screenID",coreCall(wrapper,"getScreenID"));values.put("scrollAmount",field(screen,"scrollAmount"));values.put("visibleRows",field(screen,"visibleRows"));
            var widgets=new ArrayList<Object>();for(var child:s.children())if(child.getClass().getName().startsWith("com.tiviacz.travelersbackpack."))try{
                var row=new LinkedHashMap<String,Object>();row.put("type",child.getClass().getSimpleName());row.put("bounds",coreCall(child,"getWidgetSizeAndPos"));try{row.put("open",coreCall(child,"isTabOpened"));}catch(Exception absent){}widgets.add(row);
            }catch(Exception absent){}values.put("customWidgets",widgets);
        }catch(Exception error){values.put("travelersObserverError",error.toString());}
        if(screen.getClass().getName().equals("io.ejekta.bountiful.client.BoardScreen"))try{
            Object handler=coreCall(screen,"getBoardHandler"),inventory=coreCall(handler,"getInventory");
            values.put("completed",coreCall(handler,"getTotalNumComplete"));values.put("selectedBounty",coreCall(inventory,"getSelectedIndex"));
            Object range=coreCall(field(screen,"buttonList"),"getShownRange");
            values.put("firstBountyRow",coreCall(range,"getFirst"));values.put("lastBountyRow",coreCall(range,"getLast"));
            var indices=new ArrayList<Object>();for(Object button:(List<?>)coreCall(screen,"getValidButtons"))indices.add(coreCall(button,"getBountyIndex"));
            values.put("bountyIndices",indices);
        }catch(Exception error){values.put("bountifulObserverError",error.toString());}
        if(screen.getClass().getName().endsWith(".TradingPostScreen"))try{
            values.put("tradeScroll",coreCall(screen,"tradingpost$getScrollOff"));
            values.put("selectedTrade",coreCall(screen,"tradingpost$getShopItem"));
            var nativeScreen=(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)screen;
            for(var widget:nativeScreen.children())if(widget instanceof net.minecraft.client.gui.components.EditBox box)values.put("search",box.getValue());
            var offers=((net.minecraft.world.inventory.MerchantMenu)nativeScreen.getMenu()).getOffers();
            values.put("filteredOfferCount",offers.size());var results=new ArrayList<Object>();
            for(int i=0;i<offers.size();i++)results.add(offers.get(i).getResult().save(new net.minecraft.nbt.CompoundTag()).toString());
            values.put("filteredResults",results);
        }catch(Exception error){values.put("tradingPostObserverError",error.toString());}
        if(screen.getClass().getName().equals("appeng.client.gui.me.common.MEStorageScreen"))try{
            Object repo=field(screen,"repo");
            values.put("repositorySize",coreCall(repo,"size"));values.put("search",coreCall(repo,"getSearchString"));
            values.put("sortOrder",coreCall(screen,"getSortBy").toString());values.put("sortDirection",coreCall(screen,"getSortDir").toString());
            values.put("view",coreCall(screen,"getSortDisplay").toString());
            var entries=new ArrayList<Object>();for(Object entry:(java.util.Collection<?>)coreCall(repo,"getAllEntries")){
                var data=new LinkedHashMap<String,Object>();for(String key:List.of("getWhat","getStoredAmount","getRequestableAmount"))try{data.put(key,String.valueOf(coreCall(entry,key)));}catch(Exception absent){}entries.add(data);
            }values.put("repositoryEntries",entries);
        }catch(Exception error){values.put("aeObserverError",error.toString());}
        for(String name:List.of("isLocked","isAdmin","amounts","itemsToOrder","categories","schedule","selectedAttributes"))try{
            Object value=field(screen,name);if(value==null)continue;
            if(value instanceof Number||value instanceof Boolean||value instanceof String)values.put(name,value);
            else if(value instanceof List<?> list){var rows=new ArrayList<Object>();for(Object element:list){
                if(element instanceof ItemStack stack)rows.add(stack.save(new net.minecraft.nbt.CompoundTag()).toString());
                else if(element instanceof net.minecraft.network.chat.Component component)rows.add(component.getString());
                else if(element instanceof Number||element instanceof Boolean||element instanceof String)rows.add(element);
                else if(field(element,"stack") instanceof ItemStack stack)rows.add(Map.of("item",stack.save(new net.minecraft.nbt.CompoundTag()).toString(),"count",field(element,"count")));
            }values.put(name,rows);}
            else if(name.equals("schedule"))values.put(name,coreCall(value,"write").toString());
        }catch(Exception ignored){}
        return values;
    }
'''


def qa_source(side):
    source=ROOT/"functional-tests/remaining-ui-audit/native/java/com/siu_reference/NativeUiReference.java"
    text=source.read_text(encoding="utf-8")
    old='for(String id:List.of("salts_inventory_update","salts_inventory_compat","salts_inventory_controlify"))'
    assert old in text
    text=text.replace(old,'for(String id:coreMode()?List.of("salts_inventory_compat","salts_inventory_controlify"):List.of("salts_inventory_update","salts_inventory_compat","salts_inventory_controlify"))')
    if side == 'integrated':
        text=text.replace('coreMode()?List.of("salts_inventory_compat","salts_inventory_controlify")', 'coreMode()?List.of("salts_inventory_controlify")')
    text=text.replace('mc.options.pauseOnLostFocus=false;','configureCore();mc.options.pauseOnLostFocus=false;',1)
    text=text.replace('Field f=t.getDeclaredField(name);','Field f=auditField(t,name);')
    text=text.replace('static Map<String,Object> state(){','static Map<String,Object> state(){\n        if(coreMode())return coreState();',1)
    text=text.replace('mc.player.closeContainer();','closeCore();mc.player.closeContainer();')
    text=text.replace('"siu_loaded",false','"siu_loaded",coreMode()')
    text=text.replace('history.add(reply);write("observations.json",history);write("reply.json",reply);pending=null;',
        'if(visualAudit&&!pending.has("capture")){var compact=new LinkedHashMap<String,Object>();compact.put("sequence",last);compact.put("command",reply.get("command"));compact.put("client",Map.of("screen",mc.screen==null?"none":mc.screen.getClass().getName()));history.add(compact);}else history.add(reply);write("observations.json",history);write("reply.json",reply);pending=null;')
    text=text.replace('case "inventory"->{mc.setScreen(new InventoryScreen(mc.player));}',
        'case "inventory"->{if(coreMode()){try{Class.forName("com.salts_inventory_update.api.client.desktop.DesktopClientApi").getMethod("openPlayerWorkspace").invoke(null);}catch(Exception e){throw new IllegalStateException(e);}}else mc.setScreen(new InventoryScreen(mc.player));}')
    text=text.replace('case "capture", "wait"->{}', '''case "character"->{coreCall(coreClass("InventoryDesktopScreen"),"openOrToggleCharacter",mc);}
            case "maximize-inventory"->{
                Object desktop=coreCall(coreClass("InventoryDesktopScreen"),"current",mc);
                Object window=((List<?>)field(desktop,"windows")).stream().filter(w->field(w,"kind").toString().equals("INVENTORY")).findFirst().orElseThrow();
                coreCall(desktop,"maximize",window);
            }
            case "maximize-window"->{Object desktop=coreCall(coreClass("InventoryDesktopScreen"),"current",mc);String instance=str(c,"instance","");Object window=((List<?>)field(desktop,"windows")).stream().filter(w->field(w,"apiInstanceId").toString().equals(instance)).findFirst().orElseThrow();coreCall(desktop,"maximize",window);}
            case "workspace-click"->{Object optional=coreCall(coreClass("api.client.desktop.DesktopClientApi"),"currentWorkspace");Object workspace=((Optional<?>)optional).orElseThrow();coreCall(workspace,"clickAt",UUID.fromString(str(c,"instance","")),c.get("x").getAsDouble(),c.get("y").getAsDouble(),num(c,"button",0),ClickType.valueOf(str(c,"action","PICKUP")));}
            case "native-slot-action"->{mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,num(c,"slot",0),num(c,"button",0),ClickType.valueOf(str(c,"action","PICKUP")),mc.player);}
            case "visual-mode"->{visualAudit=c.has("enabled")&&c.get("enabled").getAsBoolean();}
            case "recipe-browser"->{coreCall(coreClass("InventoryDesktopScreen"),"openOrToggleJei",mc);}
            case "open-at"->{var at=new BlockPos(num(c,"x",8),num(c,"y",65),num(c,"z",10));mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(at),Direction.UP,at,false));}
            case "pointer"->{
                double x=c.get("x").getAsDouble()*mc.getWindow().getScreenWidth()/mc.getWindow().getGuiScaledWidth(),y=c.get("y").getAsDouble()*mc.getWindow().getScreenHeight()/mc.getWindow().getGuiScaledHeight();
                Method move=Arrays.stream(mc.mouseHandler.getClass().getDeclaredMethods()).filter(m->(m.getName().equals("onMove")||m.getName().equals("method_1600"))&&Arrays.equals(m.getParameterTypes(),new Class<?>[]{long.class,double.class,double.class})).findFirst().orElseThrow();
                try{move.setAccessible(true);move.invoke(mc.mouseHandler,mc.getWindow().getWindow(),x,y);}catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}
            }
            case "native-inventory-tab"->{
                Object screen=mc.screen;int x,y;
                if(screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>){x=((Number)field(screen,"leftPos")).intValue();y=((Number)field(screen,"topPos")).intValue();}
                else {try{x=((Number)field(screen,"x")).intValue();y=((Number)field(screen,"y")).intValue();}catch(Exception absent){x=((Number)field(screen,"left")).intValue();y=((Number)field(screen,"top")).intValue();}}
                double tx=x+num(c,"index",1)*25+12,ty=y-11;mc.screen.mouseClicked(tx,ty,0);if(mc.screen!=null)mc.screen.mouseReleased(tx,ty,0);
            }
            case "native-tab-pointer", "native-pointer"->{
                Object screen=mc.screen;int x,y;
                if(screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>){x=((Number)field(screen,"leftPos")).intValue();y=((Number)field(screen,"topPos")).intValue();}
                else {try{x=((Number)field(screen,"x")).intValue();y=((Number)field(screen,"y")).intValue();}catch(Exception absent){x=((Number)field(screen,"left")).intValue();y=((Number)field(screen,"top")).intValue();}}
                double tx=(x+num(c,"offsetX",num(c,"index",1)*25+12))*(double)mc.getWindow().getScreenWidth()/mc.getWindow().getGuiScaledWidth();
                double ty=(y+num(c,"offsetY",-11))*(double)mc.getWindow().getScreenHeight()/mc.getWindow().getGuiScaledHeight();
                Method move=Arrays.stream(mc.mouseHandler.getClass().getDeclaredMethods()).filter(m->(m.getName().equals("onMove")||m.getName().equals("method_1600"))&&Arrays.equals(m.getParameterTypes(),new Class<?>[]{long.class,double.class,double.class})).findFirst().orElseThrow();
                try{move.setAccessible(true);move.invoke(mc.mouseHandler,mc.getWindow().getWindow(),tx,ty);}catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}
            }
            case "screen-close"->{if(mc.screen!=null)mc.screen.onClose();}
            case "plain-native-inventory"->{mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));}
            case "keyboard-event"->{mc.keyboardHandler.keyPress(mc.getWindow().getWindow(),num(c,"key",69),num(c,"scan",0),num(c,"action",1),num(c,"modifiers",0));}
            case "mouse-button-event"->{
                Method press=Arrays.stream(mc.mouseHandler.getClass().getDeclaredMethods()).filter(m->(m.getName().equals("onPress")||m.getName().equals("method_1601"))&&Arrays.equals(m.getParameterTypes(),new Class<?>[]{long.class,int.class,int.class,int.class})).findFirst().orElseThrow();
                try{press.setAccessible(true);press.invoke(mc.mouseHandler,mc.getWindow().getWindow(),num(c,"button",0),num(c,"action",1),num(c,"modifiers",0));}catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}
            }
            case "character-event"->{
                try{Method callback=Arrays.stream(mc.keyboardHandler.getClass().getDeclaredMethods()).filter(m->Arrays.equals(m.getParameterTypes(),new Class<?>[]{long.class,int.class,int.class})).findFirst().orElseThrow();
                    callback.setAccessible(true);callback.invoke(mc.keyboardHandler,mc.getWindow().getWindow(),num(c,"character",101),0);
                }catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}
            }
            case "native-search-focus"->{
                auditBrowser=str(c,"browser","");Object search=nativeSearch();boolean focus=c.get("focused").getAsBoolean();
                if(search instanceof net.minecraft.client.gui.components.events.GuiEventListener listener)listener.setFocused(focus);
                else throw new IllegalStateException("Native search is not a GUI input listener");
            }
            case "accessories"->{coreCall(coreClassExternal("com.salts_inventory_update.compat.accessories.AccessoriesClient"),"openFromNative");}
            case "click-chain"->{for(var entry:c.getAsJsonArray("clicks")){var point=entry.getAsJsonObject();double x=point.get("x").getAsDouble(),y=point.get("y").getAsDouble();mc.screen.mouseClicked(x,y,0);if(mc.screen!=null)mc.screen.mouseReleased(x,y,0);}}
            case "nutrition-probe"->work=server(()->{
                var levels=new ArrayList<Object>();for(int i=0;i<5;i++)levels.add(coreCall(player().getFoodData(),"getNutritionLevel",i));
                write("nutrition-state.json",Map.of("levels",levels));return true;
            });
            case "player-menu-probe"->work=server(()->{
                var craft=new ArrayList<Object>();for(int i=0;i<5;i++)craft.add(player().inventoryMenu.getSlot(i).getItem().save(new net.minecraft.nbt.CompoundTag()).toString());
                write("player-menu-state.json",Map.of("crafting",craft,"carried",player().inventoryMenu.getCarried().save(new net.minecraft.nbt.CompoundTag()).toString()));return true;
            });
            case "progression-probe"->work=server(()->{
                Object manager=coreCall(player(),"getPlayerStatsManager");Object health=Arrays.stream(coreClassExternal("net.levelz.stats.Skill").getEnumConstants()).filter(e->((Enum<?>)e).name().equals("HEALTH")).findFirst().orElseThrow();
                write("progression-state.json",Map.of("points",coreCall(manager,"getSkillPoints"),"health",coreCall(manager,"getSkillLevel",health)));return true;
            });
            case "capture", "wait"->{}''')
    text=text.replace('method.getName().equals("use")','(method.getName().equals("use")||method.getName().equals("method_9534"))')
    text=text.replace('method.getName().equals("getMenuProvider")','(method.getName().equals("getMenuProvider")||method.getName().equals("method_17454"))')
    text=text.replace('method.getName().equals("newBlockEntity")','(method.getName().equals("newBlockEntity")||method.getName().equals("method_10123"))')
    text=text[:text.rfind('}')]+EXTRA_JAVA+'\n}\n'
    return text


def prepare_qa(side):
    source=ROOT/"functional-tests/remaining-ui-audit/native/java/com/siu_reference/NativeUiReference.java"
    text=qa_source(side)
    folder=CACHE/"qa"/hashlib.sha256(text.encode()).hexdigest()[:12]
    mapped=folder/"audit-intermediary.jar"
    if mapped.exists():
        return mapped
    java_dir=folder/"source/com/siu_reference";java_dir.mkdir(parents=True,exist_ok=True)
    (java_dir/"NativeUiReference.java").write_text(text,encoding="utf-8")
    (java_dir/"NativeReferenceFabric.java").write_text('''package com.siu_reference;
public final class NativeReferenceFabric implements net.fabricmc.api.ClientModInitializer {
 public void onInitializeClient(){net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc->NativeUiReference.tick());}
}''',encoding="utf-8")
    staged=read(ROOT/"build/remaining-ui-audit/gameplay/1.20.1-fabric-native-ag02/staged-artifacts.json")
    cp=staged["runtimeClasspath"]
    classes=folder/"classes";classes.mkdir(exist_ok=True)
    arguments=['--release','17','-encoding','UTF-8','-cp',';'.join(cp),'-d',str(classes),
               str(java_dir/"NativeUiReference.java"),str(java_dir/"NativeReferenceFabric.java")]
    args_file=folder/"javac.args";args_file.write_text('\n'.join(map(java_argument,arguments)),encoding="utf-8")
    with (folder/"compile.log").open('w',encoding="utf-8") as log:
        subprocess.run([str(JAVA.with_name('javac.exe')),'@'+str(args_file.resolve())],cwd=ROOT,stdout=log,stderr=subprocess.STDOUT,check=True)
    original=folder/"audit-named.jar"
    with zipfile.ZipFile(original,'w',zipfile.ZIP_DEFLATED) as jar:
        for path in classes.rglob('*.class'):
            jar.write(path,path.relative_to(classes).as_posix())
        jar.writestr('fabric.mod.json',json.dumps({'schemaVersion':1,'id':'native_ui_reference','version':'1.0.0','environment':'client','entrypoints':{'client':['com.siu_reference.NativeReferenceFabric']},'depends':{'minecraft':'1.20.1','fabric-api':'*'}}))
    tiny=next(p for p in (GRADLE/'net.fabricmc/tiny-remapper/0.14.1').glob('*/*.jar') if not p.name.endswith(('-sources.jar','-javadoc.jar')))
    mapping=next(p for p in (GRADLE/'net.fabricmc/mapping-io/0.8.0').glob('*/*.jar') if not p.name.endswith('-sources.jar'))
    remapper_cp=[str(tiny),str(mapping)]+[s for s in cp if 'org.ow2.asm' in s]
    mappings=MC_CACHE/'loom.mappings.1_20_1.layered+hash.2198-v2/mappings.tiny'
    minecraft=next(s for s in cp if Path(s).name.startswith('minecraft-merged-'))
    command=[str(JAVA),'-cp',';'.join(remapper_cp),'net.fabricmc.tinyremapper.Main',str(original),str(mapped),str(mappings),'named','intermediary',minecraft]
    with (folder/'remap.log').open('w',encoding='utf-8') as log:
        subprocess.run(command,cwd=ROOT,stdout=log,stderr=subprocess.STDOUT,check=True)
    (folder/'lineage.json').write_text(json.dumps({'scope':'Only disposable QA classes are remapped; subject mod binaries untouched','source':str(source),'source_sha256':digest(source),'named_qa_sha256':digest(original),'intermediary_qa_sha256':digest(mapped),'mappings_sha256':digest(mappings)},indent=2)+'\n',encoding='utf-8')
    return mapped


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--fixture',type=Path,required=True)
    parser.add_argument('--side',choices=['native','core','integrated'],required=True)
    parser.add_argument('--compat-jar',type=Path)
    parser.add_argument('--core-jar',type=Path)
    parser.add_argument('--desktop-debug',action='store_true')
    parser.add_argument('--run',required=True)
    parser.add_argument('--fabric-loader',default='0.19.3')
    args=parser.parse_args()
    if not re.fullmatch('[a-z0-9-]+',args.run):
        raise ValueError('Invalid run ID')
    fixture=read(args.fixture)
    if (fixture['minecraft'],fixture['loader'])!=('1.20.1','fabric'):
        raise ValueError('Production preparation currently supports Fabric1.20.1 only')
    output=ROOT/'build/remaining-ui-audit/gameplay'/f'1.20.1-fabric-{args.side}-{args.run}'
    runtime=ROOT/'build/remaining-ui-audit/production-runtime'/f'{args.side}-{args.run}'
    if output.exists() or runtime.exists():
        raise ValueError('Preserve previous evidence; choose a fresh run ID')
    qa=prepare_qa(args.side)
    version=read(MC_CACHE/'minecraft-info.json')
    profile_path=CACHE/f'fabric-loader-{args.fabric_loader}-1.20.1.json'
    fetch(f'https://meta.fabricmc.net/v2/versions/loader/1.20.1/{args.fabric_loader}/profile/json',profile_path)
    profile=read(profile_path)
    cp=[library(record,True) for record in profile['libraries']]
    cp += [library(record) for record in version['libraries'] if allowed(record) and 'artifact' in record.get('downloads',{})]
    client=MC_CACHE/'minecraft-client.jar'
    assert digest(client,'sha1')==version['downloads']['client']['sha1']
    cp.append(client)
    assets=Path.home()/'.gradle/caches/neoformruntime/assets'
    asset_index=version['assetIndex']['id']
    if not (assets/'indexes'/f'{asset_index}.json').exists():
        asset_index='1.20.1-'+asset_index
    assert digest(assets/'indexes'/f'{asset_index}.json','sha1')==version['assetIndex']['sha1'], 'Official asset-index checksum mismatch'
    runtime.mkdir(parents=True);output.mkdir(parents=True);mods=runtime/'mods';mods.mkdir()
    inputs=[]
    for artifact in fixture['artifacts']:
        path=ROOT/artifact['path'];assert digest(path,'sha512')==artifact['sha512']
        inputs.append(('upstream',path,artifact['filename']))
    # Fabric API normally came from the dev classpath. Use the original audited
    # aggregate release in production, identically for both sides.
    retained=read(ROOT/'build/ui-modpack-audit-20261025/files.json')
    apis=[(sha,r) for sha,r in retained.items() if fixture['pack_id'] in r['packs'] and re.search(r'(?:^|/)fabric-api-[0-9]',r['path'])]
    if len(apis)!=1:
        raise ValueError('Expected one audited Fabric API release: '+str([r['path'] for _,r in apis]))
    api_sha,api=apis[0];inputs.append(('runtime-api',ROOT/'build/ui-modpack-audit-20261025/jars'/(api_sha+'.jar'),Path(api['path']).name))
    inputs.append(('qa',qa,'native-ui-reference.jar'))
    if args.side in ('core','integrated'):
        core=[args.core_jar] if args.core_jar is not None else list((ROOT/'dist/core').glob('salts_inventory_update-1.20.1-Fabric-*.jar'))
        if len(core)!=1:raise ValueError('Ambiguous production Core')
        inputs.append(('core',core[0],core[0].name))
    if args.side=='integrated':
        if args.compat_jar is None or not args.compat_jar.is_file():
            raise ValueError('Integrated evidence requires an explicit built Compatibility JAR')
        inputs.append(('compatibility',args.compat_jar,args.compat_jar.name))
    staged=[]
    for family,path,filename in inputs:
        if filename in {r['filename'] for r in staged}:raise ValueError('Duplicate staged filename '+filename)
        shutil.copy2(path,mods/filename)
        staged.append({'family':family,'file':str(path.resolve()),'filename':filename,'sha256':digest(path),'sha512':digest(path,'sha512')})
    (runtime/'options.txt').write_text('tutorialStep:none\nrenderDistance:2\nsimulationDistance:5\nguiScale:2\npauseOnLostFocus:false\nautoJump:false\n',encoding='utf-8')
    mod_ids={name for artifact in fixture['artifacts'] for name in artifact.get('mod_ids',[])}
    if 'supplementaries' in mod_ids and 'amendments' not in mod_ids:
        # Every run creates an empty disposable world. This migration notice
        # concerns old saves, and otherwise prevents the observer reaching title.
        config=runtime/'config/supplementaries-client.json';config.parent.mkdir(parents=True,exist_ok=True)
        config.write_text(json.dumps({'general':{'no_amendments_screen':True}},indent=2)+'\n',encoding='utf-8')
    if any('bclib' in a.get('mod_ids',[]) for a in fixture['artifacts']):
        settings={'version':{'didShowWelcome [default: false]':True,'check [default: true]':False}}
        config=runtime/'config/bclib/client.json';config.parent.mkdir(parents=True,exist_ok=True)
        config.write_text(json.dumps(settings,indent=2)+'\n',encoding='utf-8')
        (output/'fixture-settings.json').write_text(json.dumps({'scope':'Disposable audit only: suppress BCLib one-time welcome and optional update check identically on both sides','values':settings},indent=2)+'\n',encoding='utf-8')
    argv=['-Xms512m','-Xmx6g','-XX:ActiveProcessorCount=4','-Dfabric.development=false','-Dfabric.gameJarPath='+str(client),
          '-Dsalts_inventory_update.desktopDebug='+str(args.desktop_debug).lower(),
          '-Djava.library.path='+str(runtime/'natives'),'-Dorg.lwjgl.system.SharedLibraryExtractPath='+str(runtime/'natives'),
          '-cp',';'.join(map(str,cp)),profile['mainClass'],'--username','UIAudit','--version','1.20.1',
          '--gameDir',str(runtime),'--assetsDir',str(assets),'--assetIndex',asset_index,
          '--uuid','14ea713fe12d3d8bb7b6baf52d52d598','--accessToken','0','--userType','legacy','--versionType','release','--width','1280','--height','900']
    arguments=output/'java.args';arguments.write_text('\n'.join(map(java_argument,argv))+'\n',encoding='utf-8')
    env={'NATIVE_REFERENCE_OUTPUT':str(output.resolve()),'NATIVE_REFERENCE_LOADER':'fabric','SIU_AUDIT_CORE':str(args.side in ('core','integrated')).lower()}
    launch={'java':str(JAVA),'arguments':str(arguments.resolve()),'cwd':str(runtime.resolve()),'environment':env,'log':str((output/'launch.log').resolve())}
    (output/'launch.json').write_text(json.dumps(launch,indent=2)+'\n',encoding='utf-8')
    (output/'staged-artifacts.json').write_text(json.dumps({'minecraft':'1.20.1','loader':'fabric','fabric_loader':args.fabric_loader,
        'runtime':'production intermediary; audited subject release bytes untouched','siu_loaded':args.side in ('core','integrated'),'compatibility_loaded':args.side=='integrated','artifacts':staged,
        'classpath':[{'path':str(p),'sha256':digest(p)} for p in cp]},indent=2)+'\n',encoding='utf-8')
    print(json.dumps({'prepared':str(output),'launch':launch,'upstream_artifacts':len(fixture['artifacts']),'started':False},indent=2))


if __name__=='__main__':
    main()

