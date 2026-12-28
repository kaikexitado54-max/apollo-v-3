package apollo;

public enum Choice {
    SKY("Céu", "Normal", "Nebulosa", "Noite estrelada", "Aurora", "Marte", "Rosa"),
    CROSSHAIR("Mira", "Padrão", "Cruz", "Ponto", "Círculo", "Estrela"),
    HAT("Chapéu", "Nenhum", "Valquíria", "Chifres", "Coroa", "Cartola", "Bruxo", "Astronauta", "Cowboy"),
    WALK("Andar", "Normal", "Zumbi", "Ninja", "Robô", "Dança"),
    THEME("Cor do tema", "Roxo", "Azul", "Rosa", "Verde", "Laranja"),
    RANGE("Distância ESP", "32", "64", "96", "128"),
    PROFILE("Perfil", "1", "2", "3");

    public final String label;
    public final String[] options;
    public int index;

    Choice(String label, String... options) {
        this.label = label;
        this.options = options;
    }

    public void cycle(int step) {
        index = Math.floorMod(index + step, options.length);
    }
}
