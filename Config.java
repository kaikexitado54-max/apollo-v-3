package apollo;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    private static Path file(String name) { return FabricLoader.getInstance().getConfigDir().resolve(name); }

    public static void start() {
        try { Choice.PROFILE.index = Integer.parseInt(Files.readString(file("apollo-atual.txt")).trim()); }
        catch (Exception e) { Choice.PROFILE.index = 0; }
        load();
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) p.setProperty(m.name(), m.on + "," + m.color + "," + m.key);
        for (Choice c : Choice.values()) if (c != Choice.PROFILE) p.setProperty("c." + c.name(), "" + c.index);
        try (Writer w = Files.newBufferedWriter(file("apollo-" + Choice.PROFILE.index + ".properties"))) {
            p.store(w, "Apollo Client");
            Files.writeString(file("apollo-atual.txt"), "" + Choice.PROFILE.index);
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file("apollo-" + Choice.PROFILE.index + ".properties"))) {
            p.load(r);
            for (Module m : Module.values()) {
                String[] v = p.getProperty(m.name(), "").split(",");
                if (v.length < 3) continue;
                m.on = Boolean.parseBoolean(v[0]);
                m.color = Integer.parseInt(v[1]);
                m.key = Integer.parseInt(v[2]);
            }
            for (Choice c : Choice.values())
                if (c != Choice.PROFILE) c.cycle(Integer.parseInt(p.getProperty("c." + c.name(), "" + c.index)) - c.index);
        } catch (IOException | NumberFormatException e) { /* perfil novo: mantém o atual */ }
    }
}
