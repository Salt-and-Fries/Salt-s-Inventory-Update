const {spawn, execFileSync} = require("node:child_process");
const fs = require("node:fs");
const path = require("node:path");
const env = process.env;
const frames = path.join(env.RUNNER_TEMP, "frames");
const {DefaultArtifactClient} = require(path.join(frames, "node_modules/@actions/artifact"));
const artifacts = new DefaultArtifactClient();
const wait = ms => new Promise(resolve => setTimeout(resolve, ms));

async function main() {
  const profile = env.PROFILE === "play-backpack" ? "backpack" : "workbenches";
  const gameEnv = {...env, SIU_QA_EXPLORE: profile, SIU_QA_SUITE_TIMEOUT_MS: "1420000"};
  for (const key of Object.keys(gameEnv)) if (/TOKEN|SECRET|PASSWORD|ACTIONS_RUNTIME/.test(key)) delete gameEnv[key];
  const game = spawn("bash", [".github/ci/with-display.sh", "bash", "-c",
    'printf "%s\\n%s\\n" "$DISPLAY" "$XAUTHORITY" > "$RUNNER_TEMP/display"; exec python -B -m qa.atm.client -- "$1"', "play",
    profile + "-1.21.1"], {env: gameEnv, stdio:"inherit"});
  const output = path.join("build/gameplay-qa/packaged-native", "1.21.1-neoforge-ci-" + env.GITHUB_RUN_ID + "-" + env.GITHUB_RUN_ATTEMPT);
  while (!fs.existsSync(path.join(output,"explore.ready"))) {
    if (game.exitCode !== null || game.signalCode) throw Error("Minecraft setup failed");
    await wait(1400);
  }
  const [DISPLAY,XAUTHORITY] = fs.readFileSync(path.join(env.RUNNER_TEMP,"display"),"utf8").trim().split("\n");
  function run(app,...args) {
    return execFileSync(app,args,{env:{PATH:env.PATH, DISPLAY, XAUTHORITY},timeout:10000,encoding:"utf8"});
  }
  const ids = run("xdotool","search","--onlyvisible","--name","Minecraft").trim().split("\n");
  if (ids.length !== 1 || !/^\d+$/.test(ids[0])) throw Error("Expected a single Minecraft window");
  const focus = ids[0];
  run("xdotool","windowfocus",focus);
  console.log("QA display",DISPLAY,focus,run("xdotool","getwindowname",focus));
  const file = path.join(frames,"screen.png");
  async function capture(i) {
    await wait(880);
    run("import","-display",DISPLAY,"-window",focus,"-depth","8","PNG24:"+file);
    await artifacts.uploadArtifact("play-" + i,[file],frames,{retentionDays:1,compressionLevel:0});
  }
  await capture(0);
  const api = env.GITHUB_API_URL + "/repos/" + env.GITHUB_REPOSITORY + "/actions/workflows/remote.yml/runs?event=workflow_dispatch&per_page=15";
  let next = 1;
  while(next <= 64 && game.exitCode === null) {
    await wait(2800);
    const res = await fetch(api, {headers:{Authorization:"Bearer "+env.GH_TOKEN, "User-Agent":"siu-profile"}});
    if(!res.ok) throw Error("Scenario control unavailable " + res.status);
    const prefix = "packaged playinput-" + env.GITHUB_RUN_ID + "-" + next + "-";
    const packet = (await res.json()).workflow_runs.find(r=>r.actor.login === env.GITHUB_ACTOR &&
        r.head_sha === env.GITHUB_SHA && r.head_branch === env.GITHUB_REF_NAME && r.display_title.startsWith(prefix));
    if(!packet) continue;
    const action = packet.display_title.slice(prefix.length).split(" ")[0];
    console.log("QA input",next,action);
    if (action === "finish") break;
    if (run("xdotool","getwindowfocus").trim() !== focus) throw Error("Display focus changed");
    const click = /^(left|right|twice|shift|hover|wheelup|wheeldown)-(\d{1,4})-(\d{1,3})$/.exec(action);
    const drag = /^drag-(\d{1,4})-(\d{1,3})-(\d{1,4})-(\d{1,3})$/.exec(action);
    const key = /^key-([a-z0-9]|Escape|BackSpace|Return|ctrl\+q|ctrl\+a)$/.exec(action);
    const mouse = (x,y) => run("xdotool","mousemove","--window",focus,String(Math.min(1279,+x)),String(Math.min(899,+y)));
    if (click) {
      mouse(click[2],click[3]); await wait(220);
      if (click[1] === "shift") run("xdotool","keydown","Shift_L");
      if (click[1] !== "hover") run("xdotool","click","--repeat",click[1] === "twice" ? "2" : "1",
        ({right:"3",wheelup:"4",wheeldown:"5"})[click[1]] || "1");
      if (click[1] === "shift") run("xdotool","keyup","Shift_L");
    } else if (drag) {
      mouse(drag[1],drag[2]); await wait(170); run("xdotool","mousedown","1");
      try { for(let i=1;i<=10;i++) {
        await wait(48);
        mouse(Math.round(((10-i)*drag[1]+i*drag[3])/10), Math.round(((10-i)*drag[2]+i*drag[4])/10));
      }} finally {run("xdotool","mouseup","1");}
    } else if (key) run("xdotool","key",key[1]);
    else if (action !== "frame") throw Error("Unknown QA input");
    await capture(next++);
  }
  fs.writeFileSync(path.join(output,"manual-finish.request"),"done");
  if (game.exitCode !== null || await new Promise(resolve => game.on("exit", resolve)) !== 0) throw Error("Client failed");
}
main().catch(e=>{console.error(e);process.exit(1)});
