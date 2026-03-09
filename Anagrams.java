Staimport java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class Anagrams {

    // Keep apostrophes, remove everything else that's not a letter or apostrophe.
    private static String clean(String w) {
        return w.replaceAll("[^A-Za-z']", "").toLowerCase();
    }

    // signature: sort characters of the cleaned word
    private static String signature(String w) {
        char[] ch = w.toCharArray();
        Arrays.sort(ch);
        return new String(ch);
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java Anagrams <inputfile>");
            System.exit(1);
        }

        String inputFile = args[0];
        Charset latin1 = Charset.forName("ISO-8859-1");

        // Step 1: read words and build D (distinct words -> counts)
        Map<String, Integer> D = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(inputFile), latin1))) {

            String line;
            while ((line = br.readLine()) != null) {
                String[] words = line.split("\\s+");
                for (String w : words) {
                    String cleaned = clean(w);
                    if (cleaned.length() == 0) continue;
                    D.put(cleaned, D.getOrDefault(cleaned, 0) + 1);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            System.exit(2);
        }

        // Step 2: build A (signature -> list of words)
        Map<String, List<String>> A = new LinkedHashMap<>();
        for (String word : D.keySet()) {
            String sig = signature(word);
            A.computeIfAbsent(sig, k -> new ArrayList<>()).add(word);
        }

        // Step 3: write "anagrams" file, including cyclic permutations like the python
        Path anagramsPath = Paths.get("anagrams");
        try (BufferedWriter bw = Files.newBufferedWriter(anagramsPath, latin1)) {
            for (List<String> group : A.values()) {
                if (group.size() > 1) {
                    String anagramlist = String.join(" ", group);
                    // We write a LaTeX line ending with "\\" then newline (escaped twice in Java).
                    bw.write(anagramlist + "\\\\");
                    bw.newLine();
                    // Print cyclic permutations
                    for (int r = 0; r < group.size() - 1; r++) {
                        int space = anagramlist.indexOf(' ');
                        if (space == -1) break;
                        anagramlist = anagramlist.substring(space + 1) + " " + anagramlist.substring(0, space);
                        bw.write(anagramlist + "\\\\");
                        bw.newLine();
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error writing anagrams file: " + e.getMessage());
            System.exit(3);
        }

        // Step 4: sort lines and write latex/theAnagrams.tex with letter headings
        try {
            List<String> aa = Files.readAllLines(anagramsPath, latin1);
            aa.sort(String.CASE_INSENSITIVE_ORDER);

            Path latexDir = Paths.get("latex");
            if (!Files.exists(latexDir)) Files.createDirectories(latexDir);

            try (BufferedWriter tex = Files.newBufferedWriter(latexDir.resolve("theAnagrams.tex"), latin1)) {
                char letter = 'X';
                for (String lemma : aa) {
                    if (lemma.isEmpty()) continue;
                    char initial = lemma.charAt(0);
                    if (Character.toLowerCase(initial) != Character.toLowerCase(letter)) {
                        letter = initial;
                        tex.newLine();
                        tex.write("\\vspace{14pt}");
                        tex.newLine();
                        tex.write("\\noindent\\textbf{\\Large " + Character.toUpperCase(initial) + "}\\\\*[+12pt]");
                        tex.newLine();
                    }
                    tex.write(lemma);
                    tex.newLine();
                }
            }
            // cleanup
            Files.deleteIfExists(anagramsPath);

        } catch (IOException e) {
            System.err.println("Error creating LaTeX file: " + e.getMessage());
            System.exit(4);
        }

        System.out.println("Done: latex/theAnagrams.tex created.");
    }
}rting anarags project
