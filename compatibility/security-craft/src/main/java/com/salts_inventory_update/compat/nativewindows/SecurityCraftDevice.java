package com.salts_inventory_update.compat.nativewindows;

enum SecurityCraftDevice {
    REINFORCER("block_reinforcer"), BRIEFCASE("briefcase_inventory"),
    MODULES("customize_block"), ENTITY("customize_entity"), DISGUISE("disguise_module"),
    SCANNER("inventory_scanner"), FURNACE("keypad_furnace"), SMOKER("keypad_smoker"),
    BLAST("keypad_blast_furnace"), PROJECTOR("projector"), READER("keycard_setup"),
    POCKET("block_pocket_manager"), CHANGES("block_change_detector"), HOLDER("keycard_holder"),
    TROPHY("trophy_system"), LENS("single_lens"), LASER("laser_block"), TRADE("secure_trading_station");

    static final String MOD = "securitycraft";
    final String id;

    SecurityCraftDevice(String path) { id = MOD + ":" + path; }

    // Three item containers re-read a stack from the hands. The reinforcer
    // has its own stack field and reads a mode bit from the wire.
    boolean handContainer() {
        return this == BRIEFCASE || this == HOLDER || this == DISGUISE;
    }
}
