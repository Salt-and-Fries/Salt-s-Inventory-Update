package com.salts_inventory_update.client;

record JeiRecipeButtonRect(int x, int y, int width, int height) {
    boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }
}
