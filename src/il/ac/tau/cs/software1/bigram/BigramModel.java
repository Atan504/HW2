package il.ac.tau.cs.software1.bigram;

import java.io.*;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////
    /*
     * @post: mVocabulary = prev(mVocabulary)
     *
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException {
        String[] tempVocab = new String[MAX_VOCABULARY_SIZE];
        int size = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null && size < MAX_VOCABULARY_SIZE) {
                String[] tokens = line.split("\\s+");
                for (int i = 0; i < tokens.length; i++) {
                    if (tokens[i].isEmpty()) {
                        continue;
                    }
                    String word = normalizeWord(tokens[i]);
                    if (word != null && !containsWord(tempVocab, size, word)) {
                        tempVocab[size] = word;
                        size++;
                        if (size == MAX_VOCABULARY_SIZE) {
                            break;
                        }
                    }
                }
            }
        }

        String[] vocabulary = new String[size];
        for (int i = 0; i < size; i++) {
            vocabulary[i] = tempVocab[i];
        }
        return vocabulary;
    }

    private boolean containsWord(String[] vocab, int size, String word) {
        for (int i = 0; i < size; i++) {
            if (word.equals(vocab[i])) {
                return true;
            }
        }
        return false;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     *
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException {
        int vocabSize = vocabulary.length;
        int[][] counts = new int[vocabSize][vocabSize];

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] tokens = line.split("\\s+");
                int prevIndex = ELEMENT_NOT_FOUND;

                for (int i = 0; i < tokens.length; i++) {
                    if (tokens[i].isEmpty()) {
                        continue;
                    }
                    String normalized = normalizeWord(tokens[i]);
                    int currIndex = findIndex(vocabulary, normalized);

                    if (currIndex != ELEMENT_NOT_FOUND && prevIndex != ELEMENT_NOT_FOUND) {
                        counts[prevIndex][currIndex]++;
                    }
                    prevIndex = currIndex;
                }
            }
        }

        return counts;
    }
    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException {
        try (BufferedWriter vocWriter = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX))) {
            vocWriter.write(mVocabulary.length + " words");
            vocWriter.newLine();
            for (int i = 0; i < mVocabulary.length; i++) {
                vocWriter.write(i + "," + mVocabulary[i]);
                vocWriter.newLine();
            }
        }

        try (BufferedWriter countsWriter = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX))) {
            for (int i = 0; i < mBigramCounts.length; i++) {
                for (int j = 0; j < mBigramCounts[i].length; j++) {
                    if (mBigramCounts[i][j] != 0) {
                        countsWriter.write(i + "," + j + ":" + mBigramCounts[i][j]);
                        countsWriter.newLine();
                    }
                }
            }
        }
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException {
        String[] vocab;
        try (BufferedReader vocReader = new BufferedReader(new FileReader(fileName + VOC_FILE_SUFFIX))) {
            String header = vocReader.readLine();
            int spaceIdx = header.indexOf(' ');
            int vocabSize = Integer.parseInt(header.substring(0, spaceIdx));
            vocab = new String[vocabSize];

            String line;
            while ((line = vocReader.readLine()) != null) {
                int commaIdx = line.indexOf(',');
                int index = Integer.parseInt(line.substring(0, commaIdx));
                String word = line.substring(commaIdx + 1);
                vocab[index] = word;
            }
        }

        int[][] counts = new int[vocab.length][vocab.length];
        try (BufferedReader countsReader = new BufferedReader(new FileReader(fileName + COUNTS_FILE_SUFFIX))) {
            String line;
            while ((line = countsReader.readLine()) != null) {
                int commaIdx = line.indexOf(',');
                int colonIdx = line.indexOf(':');
                int i = Integer.parseInt(line.substring(0, commaIdx));
                int j = Integer.parseInt(line.substring(commaIdx + 1, colonIdx));
                int count = Integer.parseInt(line.substring(colonIdx + 1));
                counts[i][j] = count;
            }
        }

        mVocabulary = vocab;
        mBigramCounts = counts;
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) {
        if (sentence == null || sentence.isEmpty()) {
            return true;
        }

        String[] words = sentence.split(" ");
        int firstIdx = getWordIndex(words[0]);
        if (firstIdx == ELEMENT_NOT_FOUND) {
            return false;
        }

        for (int i = 1; i < words.length; i++) {
            int nextIdx = getWordIndex(words[i]);
            if (nextIdx == ELEMENT_NOT_FOUND || mBigramCounts[firstIdx][nextIdx] <= 0) {
                return false;
            }
            firstIdx = nextIdx;
        }

        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
