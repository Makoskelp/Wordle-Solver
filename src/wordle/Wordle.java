package wordle;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Random;
import java.util.ArrayList;

import project20280.interfaces.Entry;
import project20280.hashtable.ChainHashMap;

public class Wordle {

    //String fileName = "wordle/resources/dictionary.txt";
    String fileName = "wordle/resources/extended-dictionary.txt";
    List<String> dictionary = null;
    final int num_guesses = 5;
    final long seed = 42;
    //Random rand = new Random(seed);
    Random rand = new Random();

    static final String winMessage = "CONGRATULATIONS! YOU WON! :)";
    static final String lostMessage = "YOU LOST :( THE WORD CHOSEN BY THE GAME IS: ";
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_GREEN_BACKGROUND = "\u001B[42m";
    public static final String ANSI_YELLOW_BACKGROUND = "\u001B[43m";
    public static final String ANSI_GREY_BACKGROUND = "\u001B[100m";

    ChainHashMap<Character, Integer> letterFrequencyMap = new ChainHashMap<>();
    ChainHashMap<String, Integer> wordFrequencyMap = new ChainHashMap<>();

    Wordle() {
        this.dictionary = readDictionary(fileName);
        buildLetterFrequencyMap();
        buildWordFrequencyMap();

        //System.out.println("Letter Frequency Map: " + letterFrequencyMap);
        //System.out.println("Word Frequency Map: " + wordFrequencyMap);
    }

    public static void main(String[] args) {
        Wordle game = new Wordle();
        String target = game.getRandomTargetWord();
        game.play(target);
    }

    private void buildLetterFrequencyMap() { //calculates the frequency of each letter
        for (String word : dictionary) {
            for (char letter : word.toCharArray()) {
                Integer currentFrequency = letterFrequencyMap.get(letter);
                if (currentFrequency == null) {
                    letterFrequencyMap.put(letter, 1);
                } else {
                    letterFrequencyMap.put(letter, currentFrequency + 1);
                }
            }
        }
    }

    private void buildWordFrequencyMap() {//populates ChainHashMap with words and their frequency scores
        for (String word : dictionary) {
            int wordFrequency = 0;
            for (char letter : word.toCharArray()) {
                Integer letterFrequency = letterFrequencyMap.get(letter);
                if (letterFrequency != null) {
                    wordFrequency += letterFrequency;
                }
            }
            wordFrequencyMap.put(word, wordFrequency);
        }

    }

    public void updateWordFrequencyMap(String guess, String[] hint) {
        List<String> wordsToRemove = new ArrayList<>();
        
        for (String currentWord : wordFrequencyMap.keySet()) {
            boolean isConsistent = true;
            for (int i = 0; i < 5 && isConsistent; i++) {
                char guessChar = guess.charAt(i);
                char wordChar = currentWord.charAt(i);
                if (hint[i].equals("+")) {
                    if (guessChar != wordChar) {
                        isConsistent = false;
                    }
                } else if (hint[i].equals("o")) {
                    if (!currentWord.contains(String.valueOf(guessChar)) || guessChar == wordChar) {
                        isConsistent = false;
                    }
                } else if (hint[i].isEmpty()) {
                    if (currentWord.contains(String.valueOf(guessChar))) {
                        isConsistent = false;
                    }
                }
            }
            if (!isConsistent) {
                wordsToRemove.add(currentWord);
            }
        }
    
        for (String wordToRemove : wordsToRemove) {
            wordFrequencyMap.remove(wordToRemove);
        }
    }
    
    

    public void play(String target) {
        for (int i = 0; i < num_guesses; ++i) {//5 game rounds

            String guess = suggestNextBestGuess(); //guess = most likely next word
            System.out.println("Guess: " + guess);
    
            if (guess.equals(target)) { //win condition
                win(target);
                return;
            }

            String[] hint = generateHintArray(guess, target); //generate hint
            printHint(hint);
    
            updateWordFrequencyMap(guess, hint); //use guess and its hint to reduce possible words
        }

        lost(target);   //loss condition
    }

    public String[] generateHintArray(String guess, String target) {
        String[] hint = new String[num_guesses];
        for (int i = 0; i < num_guesses; i++) {
            char guessChar = guess.charAt(i);
            char targetChar = target.charAt(i);
            if (guessChar == targetChar)
            {
                hint[i] = "+";
            }
            else if (target.contains(String.valueOf(guessChar)))
            {
                hint[i] = "o";
            }
            else
            {
                hint[i] = "";
            }
        }
        return hint;
    }

    public void printHint(String[] hint) {
        System.out.print("Hint: ");
        for (String h : hint) {
            switch (h) {
                case "+":
                    System.out.print("+");
                    break;
                case "o":
                    System.out.print("o");
                    break;
                default:
                    System.out.print("_");
                    break;
            }
        }
        System.out.println();
    }
    
    public String suggestNextBestGuess() {
        int maxFrequency = 0;
        String bestGuess = null;
    
        for (Entry<String, Integer> entry : wordFrequencyMap.entrySet()) {
            String word = entry.getKey();
            int frequency = entry.getValue();
            
            if (frequency > maxFrequency) {
                maxFrequency = frequency;
                bestGuess = word;
            }
        }
    
        return bestGuess;
    }
    
    public void lost(String target) {
        System.out.println();
        System.out.println(lostMessage + target.toUpperCase() + ".");
        System.out.println();

    }

    public void win(String target) {
        System.out.println(ANSI_GREEN_BACKGROUND + target.toUpperCase() + ANSI_RESET);
        System.out.println();
        System.out.println(winMessage);
        System.out.println();
    }

    public String getRandomTargetWord() {
        // generate random values from 0 to dictionary size
        return dictionary.get(rand.nextInt(dictionary.size()));
    }

    public List<String> readDictionary(String fileName) {
        List<String> wordList = new ArrayList<>();

        try {
            // Open and read the dictionary file
            InputStream in = this.getClass().getClassLoader().getResourceAsStream(fileName);
            assert in != null;
            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            String strLine;

            //Read file line By line
            while ((strLine = reader.readLine()) != null) {
                wordList.add(strLine.toLowerCase());
            }
            //Close the input stream
            in.close();

        } catch (Exception e) {//Catch exception if any
            System.err.println("Error: " + e.getMessage());
        }
        return wordList;
    }
}
