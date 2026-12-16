package com.specu.food_truck_eater.config;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// Origines du front de développement (Vite) autorisées à appeler l'API et le WebSocket depuis un navigateur.
// Toujours autorisée : http://localhost:5173. S'ajoutent les IP listées dans app.cors.ips-autorisees
// (variable d'environnement CORS_IPS_AUTORISEES, séparées par des virgules), pour tester depuis un téléphone
// sur le même réseau : npm run dev -- --host, puis http://<ip-du-pc>:5173.
@Component
public class OriginesAutorisees {

    static final int PORT_FRONT = 5173;

    private static final Pattern IPV4 = Pattern.compile("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$");

    private final List<String> origines;

    public OriginesAutorisees(@Value("${app.cors.ips-autorisees:}") String ips) {
        List<String> liste = new ArrayList<>();
        liste.add("http://localhost:" + PORT_FRONT);
        for (String brute : ips.split(",")) {
            String ip = brute.trim();
            if (ip.isEmpty()) {
                continue;
            }
            if (!ipValide(ip)) {
                throw new IllegalStateException("IP invalide dans CORS_IPS_AUTORISEES : « " + ip + " » (format attendu : 192.168.1.11)");
            }
            liste.add("http://" + ip + ":" + PORT_FRONT);
        }
        this.origines = List.copyOf(liste);
    }

    public List<String> origines() {
        return origines;
    }

    private static boolean ipValide(String ip) {
        Matcher m = IPV4.matcher(ip);
        if (!m.matches()) {
            return false;
        }
        for (int i = 1; i <= 4; i++) {
            if (Integer.parseInt(m.group(i)) > 255) {
                return false;
            }
        }
        return true;
    }
}
