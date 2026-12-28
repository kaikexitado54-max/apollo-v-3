package apollo;

public enum Module {
    FLY("Voar",0), SPEED("Velocidade",0), SPRINT("Auto Sprint",0), SPIDER("Aranha",0), STEP("Subir Blocos",0), NOFALL("Sem Queda",0),
    KILLAURA("KillAura (mobs)",1),
    ESP("ESP de Entidades",2), FULLBRIGHT("Visão Noturna",2), FREELOOK("Free Look",2), HUD("HUD Apollo",2),
    CHEST("Baús",3,0xFFFFB02E), ENDER("Baú do Ender",3,0xFFB45CFF), BARREL("Barris",3,0xFFC08050), SHULKER("Shulkers",3,0xFFFF6FB5), STORAGE("Outros",3,0xFF6FD8FF),
    XRAY("X-Ray LIGAR",4), DIAMOND("Diamante",4), IRON("Ferro",4), GOLD("Ouro",4), EMERALD("Esmeralda",4), DEBRIS("Netherite",4), REDSTONE("Redstone",4), COAL("Carvão",4), LAPIS("Lápis",4), COPPER("Cobre",4),
    HALO("Anel de Saturno",5), ORBIT("Lua e Planeta",5), WINGS("Asas Estelares",5), COMET("Rastro de Cometa",5), CONSTELLATION("Constelação",5), HEADLESS("Sem Cabeça",5), GHOSTLEG("Perna de Osso",5);

    public final String label;
    public final int category;
    public boolean on;
    public int color, key = -1;

    Module(String label, int category) { this(label, category, 0xFF8FE3FF); }

    Module(String label, int category, int color) {
        this.label = label;
        this.category = category;
        this.color = color;
        this.on = name().equals("HUD") || name().equals("DIAMOND") || name().equals("DEBRIS");
    }
}
