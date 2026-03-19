package com.agricolacertini.business.util;

import com.agricolacertini.application.model.domain.Mangime;
import com.agricolacertini.application.model.domain.Scatole;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Parser {

    public static List<Mangime> parseNoteMangime(String noteMangime) {
        final List<Mangime> result = new ArrayList<>();

        if (noteMangime == null || noteMangime.isBlank()) {
            return List.of();
        }

        // es: "Mangime 1: 0.66 €/kg x 3 kg = 1.98 € | Mangime 2: 0.55 €/kg x 5 kg = 2.75 €"
        String[] parti = noteMangime.split("\\|");

        Pattern pattern = Pattern.compile(
                ".*:\\s*([0-9]+(?:\\.[0-9]+)?)\\s*€/kg\\s*x\\s*([0-9]+(?:\\.[0-9]+)?)\\s*kg\\s*=\\s*([0-9]+(?:\\.[0-9]+)?)\\s*€"
        );

        for (String p : parti) {
            String trimmed = p.trim();
            Matcher m = pattern.matcher(trimmed);
            if (m.matches()) {
                BigDecimal prezzoKg = new BigDecimal(m.group(1));
                BigDecimal kg = new BigDecimal(m.group(2));
                BigDecimal totale = new BigDecimal(m.group(3));

                Mangime mangime = new Mangime();
                mangime.setPrezzoKg(prezzoKg);
                mangime.setKg(kg);
                mangime.setTotale(totale);

                result.add(mangime);
            }
        }

        return result;
    }

    public static List<Scatole> parseNoteScatole(String noteScatole) {
        if (noteScatole == null || noteScatole.isBlank()) {
            return List.of();
        }

        // "Scatola 1: 0.66 € x 3 = 1.98 € | Scatola 2: 0.55 € x 5 = 2.75 €"
        String[] parti = noteScatole.split("\\|");

        Pattern pattern = Pattern.compile(
                ".*:\\s*([0-9]+(?:\\.[0-9]+)?)\\s*€\\s*x\\s*([0-9]+)\\s*=\\s*([0-9]+(?:\\.[0-9]+)?)\\s*€"
        );

        List<Scatole> result = new ArrayList<>();

        for (String p : parti) {
            String trimmed = p.trim();
            Matcher m = pattern.matcher(trimmed);
            if (m.matches()) {
                BigDecimal prezzoUnitario = new BigDecimal(m.group(1));
                int quantita = Integer.parseInt(m.group(2));
                BigDecimal totale = new BigDecimal(m.group(3));

                Scatole scatola = new Scatole();
                scatola.setPrezzoUnitario(prezzoUnitario);
                scatola.setQuantita(quantita);
                scatola.setTotale(totale);

                result.add(scatola);
            }
        }

        return result;
    }


}
