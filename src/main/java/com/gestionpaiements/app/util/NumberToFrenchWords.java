package com.gestionpaiements.app.util;

/**
 * Convertit un nombre (dirhams et centimes) en toutes lettres en français.
 * Supporte les valeurs positives jusqu'à plusieurs millions.
 * La partie décimale représente les centimes (0-99).
 * Exemple : 1250.50 -> "mille deux cent cinquante dirhams et cinquante centimes"
 */
public class NumberToFrenchWords {

    private static final String[] UNITES = {
        "", "un", "deux", "trois", "quatre", "cinq", "six", "sept", "huit", "neuf",
        "dix", "onze", "douze", "treize", "quatorze", "quinze", "seize",
        "dix-sept", "dix-huit", "dix-neuf"
    };

    private static final String[] DIZAINES = {
        "", "", "vingt", "trente", "quarante", "cinquante", "soixante",
        "soixante-dix", "quatre-vingt", "quatre-vingt-dix"
    };

    private static String convertirCentaines(int n) {
        StringBuilder sb = new StringBuilder();
        int centaines = n / 100;
        int reste = n % 100;
        if (centaines > 0) {
            if (centaines == 1) {
                sb.append("cent");
            } else {
                sb.append(UNITES[centaines]).append(" cent");
            }
            if (reste > 0) {
                sb.append(" ");
            }
        }
        if (reste > 0) {
            sb.append(convertirMoinsCent(reste));
        }
        return sb.toString().trim();
    }

    private static String convertirMoinsCent(int n) {
        if (n < 20) {
            return UNITES[n];
        }
        int dizaines = n / 10;
        int unités = n % 10;
        StringBuilder sb = new StringBuilder();
        switch (dizaines[dizaines]) {
            case "vingt":
                sb.append("vingt");
                if (unités == 1) {
                    sb.append("-et-un");
                } else if (unités > 1 && unités <= 9) {
                    sb.append("-").append(UNITES[unités]);
                }
                break;
            case "trente":
                sb.append("trente");
                if (unités > 0) {
                    sb.append("-").append(UNITES[unités]);
                }
                break;
            case "quarante":
                sb.append("quarante");
                if (unités > 0) {
                    sb.append("-").append(UNITES[unités]);
                }
                break;
            case "cinquante":
                sb.append("cinquante");
                if (unités > 0) {
                    sb.append("-").append(UNITES[unités]);
                }
                break;
            case "soixante":
                sb.append("soixante");
                if (unités > 0) {
                    sb.append("-").append(UNITES[unités]);
                }
                break;
            case "soixante-dix":
                // 60-79: soixante-dix, soixante et onze, etc.
                sb.append("soixante");
                if (unités == 0) {
                    sb.append("-dix");
                } else if (unités == 1) {
                    sb.append("-et-onze");
                } else {
                    sb.append("-").append(UNITES[10 + unités]); // onze, douze...
                }
                break;
            case "quatre-vingt":
                // 80-99
                sb.append("quatre-vingts");
                if (unités > 0 && unités != 1) { // 81-99 except 81? Actually 81 is "quatre-vingt-un"
                    // For 81 we need "quatre-vingt-un"
                    if (unités == 1) {
                        sb.append("-un");
                    } else {
                        sb.append("-").append(UNITES[unités]);
                    }
                }
                // Actually proper French: 80 = quatre-vingts, 81 = quatre-vingt-un, 82 = quatre-vingt-deux, etc.
                // For 80 we keep the "s". For 81-99 we drop the s and add -un, -deux...
                if (unités == 0) {
                    // keep s
                } else {
                    // remove trailing s
                    sb.setLength(sb.length() - 1); // remove the last 's'
                    if (unités == 1) {
                        sb.append("-un");
                    } else {
                        sb.append("-").append(UNITES[unités]);
                    }
                }
                break;
            case "quatre-vingt-dix":
                // 90-99: quatre-vingt-dix, quatre-vingt-onze, etc.
                sb.append("quatre-vingt");
                if (unités == 0) {
                    sb.append("-dix");
                } else if (unités == 1) {
                    sb.append("-et-onze");
                } else {
                    sb.append("-").append(UNITES[10 + unités]);
                }
                break;
            default:
                // fallback
                sb.append(DIZAINES[dizaines]);
                if (unités > 0) {
                    sb.append("-").append(UNITES[unités]);
                }
        }
        return sb.toString();
    }

    /**
     * Convertit un entier positif en lettres en français.
     */
    private static String convertirEntier(long nombre) {
        if (nombre == 0) {
            return "zéro";
        }
        StringBuilder sb = new StringBuilder();
        long milliards = nombre / 1_000_000_000L;
        nombre %= 1_000_000_000L;
        long millions = nombre / 1_000_000L;
        nombre %= 1_000_000L;
        long milliers = nombre / 1000L;
        nombre %= 1000L;

        if (milliards > 0) {
            sb.append(convertirEntier(milliards)).append(" milliard");
            if (milliards > 1) {
                sb.append('s');
            }
            if (nombre > 0) {
                sb.append(' ');
            }
        }
        if (millions > 0) {
            sb.append(convertirEntier(millions)).append(" million");
            if (millions > 1) {
                sb.append('s');
            }
            if (nombre > 0) {
                sb.append(' ');
            }
        }
        if (milliers > 0) {
            sb.append(convertirEntier(milliers)).append(" mille");
            if (nombre > 0) {
                sb.append(' ');
            }
        }
        if (nombre > 0) {
            sb.append(convertirCentaines((int) nombre));
        }
        return sb.toString().trim();
    }

    /**
     * Convertit un montant (dirhams et centimes) en toutes lettres en français.
     *
     * @param montant montant en dirhams, peut contenir deux décimales pour les centimes
     * @return représentation en lettres, ex: "mille deux cent cinquante dirhams et cinquante centimes"
     */
    public static String convertirMontantEnLettres(double montant) {
        if (montant < 0) {
            throw new IllegalArgumentException("Le montant ne peut pas être négatif");
        }
        long dirhams = (long) Math.floor(montant);
        int centimes = (int) Math.round((montant - dirhams) * 100);
        // Adjust for rounding edge cases
        if (centimes >= 100) {
            dirhams++;
            centimes -= 100;
        }
        String dirhamsWords = convertirEntier(dirhams);
        StringBuilder result = new StringBuilder();
        result.append(dirhamsWords).append(" dirham");
        if (dirhams > 1) {
            result.append('s');
        }
        if (centimes > 0) {
            result.append(" et ");
            String centimesWords = convertirEntier(centimes);
            result.append(centimesWords).append(" centime");
            if (centimes > 1) {
                result.append('s');
            }
        } else {
            // if no centimes, we could still add "et zéro centime" but omit for brevity
        }
        return result.toString();
    }

    // Simple test (can be removed)
    public static void main(String[] args) {
        System.out.println(convertirMontantEnLettres(1250.50));
        System.out.println(convertirMontantEnLettres(0.99));
        System.out.println(convertirMontantEnLettres(1.00));
        System.out.println(convertirMontantEnLettres(1000));
        System.out.println(convertirMontantEnLettres(2_500_000));
    }
}