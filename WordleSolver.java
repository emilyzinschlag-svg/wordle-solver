package WordleSolver;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WordleSolver {
    private static final String DICTIONARY_PATH = "WordleSolver/words.txt";
    private static final List<String> DICTIONARY;
    private final char NON_ALPHABET_CHAR = '-';

    private final String answer; 
    private final int alphabetSize = 26;
    private final int[] ansCharCounts;

    static {
        DICTIONARY = getDictionary();
    }

    public WordleSolver(String answer) {
        answer = answer.strip();
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("Answer must not be blank");
        }
        this.answer = answer;
        this.ansCharCounts = getCharCounts(answer);
        
        checkValidAnswer(answer, DICTIONARY);
    }

    private static List<String> getDictionary() {
        List<String> res = new ArrayList<>();
        try {
            BufferedReader br = new BufferedReader(new FileReader(DICTIONARY_PATH));

            String word;
            while ((word = br.readLine()) != null) {
                res.add(word);
            }

            return res;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private int[] getCharCounts(String string) {
        int[] occs = new int[alphabetSize];
        for (int i = 0; i < string.length(); i++) {
            int idx = (int)string.charAt(i) - (int)'a';
            occs[idx]++;
        }
        return occs;
    }

    private void checkValidAnswer(String answer, List<String> dictionary) {
        if (dictionary == null) {
            throw new IllegalStateException("Dictionary must not be null."); 
        }

        boolean validAnswer = dictionary.stream()
            .parallel()
            .anyMatch(s -> s.equals(answer));

        if (!validAnswer) {
            throw new IllegalArgumentException(String.format("Answer is not in dicitonary: %s.", answer));
        }
    }

    public void solve() {
        if (DICTIONARY == null) {
            throw new IllegalStateException("Dictionary must not be null."); 
        }
        List<Util.Pair<String, int[]>> curr = DICTIONARY.stream()
            .parallel()
            .filter(s -> s.length() == answer.length() && s.matches("[a-z]+"))
            .map(s -> new Util.Pair<String, int[]>(s, getCharCounts(s)))
            .collect(Collectors.toList());

        int len = answer.length();
        int[] lowerBounds = new int[alphabetSize];

        char[] mustBe = new char[len];
        boolean[][] mustNotBe = new boolean[alphabetSize][len];
        Arrays.fill(mustBe, NON_ALPHABET_CHAR);

        State state = new State(lowerBounds, mustBe, mustNotBe);

        long candidates;
        while ((candidates = curr.size()) > 1) {
            String guess = getGuess(curr, DICTIONARY, state);
            System.out.println(String.format("Guess: %s, Candidates: %d", guess, candidates));
            curr = processGuess(guess, curr, state);
        }

        if (curr.isEmpty()) {
            throw new IllegalStateException("Possible valid words is empty.");
        }
        
        String res = curr.getFirst().key();
        
        if (res.equals(answer)) {
            System.out.println(String.format("Successfully solved for answer %s!", res));
        } else {
            throw new IllegalStateException(
                    String.format("Result %s does not match answer %s.", res, answer));
        }
          
    }

    private String getGuess(List<Util.Pair<String, int[]>> curr, List<String> dictionary, State state) {
        // todo: make more sophistaced
        
        // Util.Pair<String, int[]> res = curr.findFirst()
        //     .orElseThrow(() -> new IllegalStateException("Possible valid words is empty."));

        if (curr.isEmpty()) {
            throw new IllegalStateException("Possible valid words is empty.");
        }

        return curr.getFirst().key();

    }

    private List<Util.Pair<String, int[]>> processGuess(String guess, List<Util.Pair<String, int[]>> input, State state) {
        Stream<Util.Pair<String, int[]>> curr = input.stream();
        int[] guessCharCounts = getCharCounts(guess);

        for (int i = 0; i < alphabetSize; i++) {
            if (guessCharCounts[i] > state.lowerBounds[i] && state.lowerBounds[i] < ansCharCounts[i]) {
                int newLowerBound = Math.min(guessCharCounts[i], ansCharCounts[i]);
                state.lowerBounds[i] = newLowerBound;
                int j = i;

                curr = curr.parallel()
                        .filter(p -> p.value()[j] >= newLowerBound);
            }
        }

        int len = guess.length();
        for (int i = 0; i < len; i++) {
            int j = i;
            char guessChar = guess.charAt(i);
            char ansChar = answer.charAt(i);

            if (guessChar == ansChar) {
                if (state.mustBe[i] == NON_ALPHABET_CHAR) {
                    state.mustBe[i] = ansChar;
                    
                    curr = curr.parallel()
                            .filter(p -> p.key().charAt(j) == ansChar);
                }
            } else {
                int rowIdx = (int)guessChar - (int)'a';
                if (state.mustNotBe[rowIdx][i] == false) {
                    state.mustNotBe[rowIdx][i] = true;

                    curr = curr.parallel()
                        .filter(p -> p.key().charAt(j) != guessChar);
                }
            }
        }
        return curr.collect(Collectors.toList());
    }

    private static record State(int[] lowerBounds, char[] mustBe, boolean[][] mustNotBe) {}
}
