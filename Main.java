package WordleSolver;
// Goal: Practice using streams 

// lets generalize to N letter words
// after each turn, the player can provide 
// - letter position pairs that are a match (green guesses)
// - letter position pairs that are not a match (non-green guesses)
// - knowledge that it contains a minimum number of a certain letter (yellow guesses)
// - knowledge that it contains a maximum number of a certain letter (gray guesses)

// might be more efficient to just also make a wordle generator and 
// hook this up to it for automation

public class Main {
    public static void main(String[] args) {
        if (args.length != 1 || args[0].length() == 0) {
            usage();
        }

        String answer = args[0];
        WordleSolver w = new WordleSolver(answer);
        w.solve();
    }

    private static void usage() {
        System.out.println("Usage: java Main.java <word>");
    }
}
