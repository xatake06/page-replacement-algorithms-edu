package client;

import java.util.Locale;

public class Launcher {
    public static void main(String[] args) {
        Locale.setDefault(Locale.of("ru", "RU"));
        Main.main(args);
    }
}

