package WordleSolver;
public class Util {
    public static boolean containsWhiteSpace(String string) {
        return string.codePoints() 
            .anyMatch(Character::isWhitespace);
    }

    public record Pair<K, V>(K key, V value) {}
}