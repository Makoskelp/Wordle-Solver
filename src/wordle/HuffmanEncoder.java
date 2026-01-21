package wordle;

import java.util.*;

public class HuffmanEncoder {

    //each node contains a character, its frequency and points to the node on the left and right
    private static class Node {
        Node left, right;
        char character;
        int frequency;

        Node(char character, int frequency) {
            this.character = character;
            this.frequency = frequency;
        }
    }

    //method to count frequency of each letter
    private Map<Character, Integer> buildFrequencyMap(List<String> words) {
        Map<Character, Integer> frequencyMap = new HashMap<>();
        for (String word : words) {
            for (char c : word.toCharArray()) {
                frequencyMap.put(c, frequencyMap.getOrDefault(c, 0) + 1);
            }
        }
        return frequencyMap;
    }

    //builds tree out of character nodes based on their frequency
    private Node buildHuffmanTree(Map<Character, Integer> frequencyMap) {
        PriorityQueue<Node> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(node -> node.frequency));

        for (Map.Entry<Character, Integer> entry : frequencyMap.entrySet()) {
            Node newNode = new Node(entry.getKey(), entry.getValue());
            priorityQueue.offer(newNode);
        }

        while (priorityQueue.size() > 1) {
            Node firstNode = priorityQueue.poll();
            Node secondNode = priorityQueue.poll();
            Node newNode = new Node('\0', firstNode.frequency + secondNode.frequency);
            newNode.left = firstNode;
            newNode.right = secondNode;
            priorityQueue.offer(newNode);
        }

        return priorityQueue.poll();
    }

    //assigns 0s and 1s to each root of the tree
    private void generateCodes(Node root, String code, Map<Character, String> codes) {
        if (root == null) {
            return;
        }
        if (root.character != '\0') {
            codes.put(root.character, code);
        }
        generateCodes(root.left, code + "0", codes);
        generateCodes(root.right, code + "1", codes);
    }

    //builds huffman tree and creates code for each character based on its roots
    public Map<Character, String> encode(List<String> words) {
        Map<Character, Integer> frequencyMap = buildFrequencyMap(words);
        Node root = buildHuffmanTree(frequencyMap);
        Map<Character, String> codes = new HashMap<>();
        generateCodes(root, "", codes);
        return codes;
    }

    //creates code for each word based on its characters
    public List<String> encodeWords(List<String> words, Map<Character, String> codes) {
        List<String> encodedWords = new ArrayList<>();
        for (String word : words) {
            StringBuilder encodedWord = new StringBuilder();
            for (char c : word.toCharArray()) {
                encodedWord.append(codes.get(c));
            }
            encodedWords.add(encodedWord.toString());
        }
        return encodedWords;
    }

    public static void main(String[] args) {
        Wordle wordle = new Wordle();//constructor
        List<String> words = wordle.dictionary; //reads dictionary into a list of strings
        HuffmanEncoder encoder = new HuffmanEncoder();  //constructor
        Map<Character, String> codes = encoder.encode(words); //calls encoder with list of words
        List<String> encodedWords = encoder.encodeWords(words, codes);  //creates a list of encoded words

        for (int i = 0; i < words.size(); i++) {    //gets and prints each word ands its code
            String word = words.get(i);
            String encodedWord = encodedWords.get(i);
            System.out.println(word + " " + encodedWord);
        }
    }
}
