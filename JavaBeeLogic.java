import java.util.Random;
import java.util.Scanner;
import java.util.Arrays;
import java.awt.event.KeyEvent;
import java.io.*;

//Handles the logic for the JavaBee game
public class JavaBeeLogic{
   
   
   //Name of dictionary file (containing English words to validate guesses against)
   private static final String DICTIONARY_FILENAME = "dictionary.txt";   
    
   //Total number of hives in the game
   public static final int HIVE_COUNT = 7;
      
   //Required Min/Max length for a valid player guess
   public static final int MIN_WORD_LENGTH = 4;
   public static final int MAX_WORD_LENGTH = 19;    
   
   
   //Required Min/Max number of formable words for a randomized hive
   public static final int MIN_FORMABLE = 30;
   public static final int MAX_FORMABLE = 110;    
   
   //Collection of various letters (vowels only, consonants only, all letters)
   public static final String VOWEL_CHARS = "AEIOU";  
   public static final String CONSONANT_CHARS = "BCDFGHJKLMNPQRTVWXYZ"; //removed an S
   public static final String ALL_CHARS = VOWEL_CHARS + CONSONANT_CHARS;
   
   //The various score title thresholds and their respective titles
   public static final double[] TITLE_PERCENTS = {0, 0.02, 0.05, 0.08, 0.15, 0.25, 0.4, 0.5, 0.7};
   public static final String[] TITLE_NAMES = {"Beginner", "Good Start", "Moving Up", 
      "Good", "Solid", "Nice", "Great", 
      "Amazing", "Genius"};
   
   //Text for different error messages that occur for various invalid inputs
   private static final String ERROR_TOO_LONG = "Too long...";
   private static final String ERROR_TOO_SHORT = "Too short...";
   private static final String ERROR_MISSING_CENTER = "Missing yellow letter...";
   private static final String ERROR_INVALID_LETTER = "Contains non-hive letter...";   
   private static final String ERROR_ALREADY_FOUND = "Already in word bank...";  
   private static final String ERROR_NOT_WORD = "Not in dictionary...";
   
   //Character codes for the enter and backspace key press
   public static final char ENTER_KEY = KeyEvent.VK_ENTER;
   public static final char BACKSPACE_KEY = KeyEvent.VK_BACK_SPACE;  
   
     
   
   //Use me for generating random numbers (see https://docs.oracle.com/javase/8/docs/api/java/util/Random.html)!
   private static final Random rand = new Random(); 

      

   //...Feel free to add more **FINAL** variables of your own!
   public static final int ALL_CHARS_LENGTH = ALL_CHARS.length();
   public static final int PANGRAM_SCORE = 7;
   public static final int ADJUST_FOR_LENGTH_FOR_POINTS = 3;
   



   
   
   //******************   NON-FINAL GLOBAL VARIABLES   ******************
   //********  YOU CANNOT ADD ANY ADDITIONAL NON-FINAL GLOBALS!  ******** 
   //********     YOU WILL ONLY NEED THESE FOR MILESTONE #2       ********
   
   
   //An  array storing all of the formable words given the chosen hive letters
   public static String[] formableWords = new String[MAX_FORMABLE];   
   
   //The maximum number of points possible given the game's chosen hive letters
   public static int possiblePoints = 0;
   
   
   
   //*******************************************************************
   
   
   //This function gets called ONCE when the game is very first launched
   //before the user has the opportunity to do anything.
   //
   //Should perform any initialization that needs to happen at the start of the game,
   //and return the randomly chosen hive letters as a char array.  Whichever letter
   //is at index 0 of the array will be the center (yellow) hive letter, the remainder
   //will be the outer (gray) hive letters.
   //
   //The returned char array:
   //  -must be seven letters long
   //  -cannot have duplicate letters
   //  -cannot have an 'S' as one of its letters
   //  -must contain AT LEAST one vowel character (AEIOU) 
   //   (additionally: if the array only contains one vowel, it should be 
   //    possible for the vowel to be in any hive, including the center)
   public static char[] initGame(){
      char[] initialized = verifiedRandomizedLetters();
      JavaBeeGUI.setTitle(TITLE_NAMES[0]);
      return initialized; 
   }
   
  //generates a random set of letters wihtout taking formable words into account
   public static char [] generateRandomLetters(){
      char [] randomizedLetters = new char[HIVE_COUNT];
      //uses a vowel count to determine if there is a vowel already in the array
      //when checking if a vowel MUST be added in the last spot
      int vowelCount = 0;
      //randomizes the letters for the first 6 spots from all characters (excluding S)
      //does this to later ensure there is at least one vowel
      for (int i = 0; i < 6; i++){
         int randomNumber = rand.nextInt(ALL_CHARS_LENGTH);
         while (true){
            char randomChar = ALL_CHARS.charAt(randomNumber);
            //prevents letters from being added twice
            if (isin(randomChar, randomizedLetters))
               randomNumber = rand.nextInt(ALL_CHARS_LENGTH);
            else {
               //uses a helper function to check if a vowel is being added
               if (isinString(String.valueOf(randomChar), VOWEL_CHARS)){
                  vowelCount++;
               }
               randomizedLetters[i] = randomChar;
               //uses a break statement to break out of while loop and move to the next 
               //letter selection 
               break; 
            }
         } 
      }
      //adds a vowel if there are none yet in the set of randomized letters
      if (vowelCount < 1)
         randomizedLetters[6] = VOWEL_CHARS.charAt(rand.nextInt(5));
      else {
         char randomLastLetter = ALL_CHARS.charAt(rand.nextInt(ALL_CHARS_LENGTH));
         //follows same logic as described above
         while(true){
            if (isin(randomLastLetter, randomizedLetters))
               randomLastLetter = ALL_CHARS.charAt(rand.nextInt(ALL_CHARS_LENGTH));
            else {
               randomizedLetters[6] = randomLastLetter;
               break;
         }
      }
   }
      return randomizedLetters;
   }
   
   //function that determines the number of formable words based on an array of letters
   //and a file containing valid words, returns -1 if a pangram cannot be made
   public static int countsFormableWords(char[] letters, String filename){
      File fileDict = new File(filename); 
      Scanner sc;
      int wordsFound = 0;
      try {
         //uses a boolean to prohibit a nonformable word from being added
         //to formable words and increasing the count for formable words
         boolean loopBroken = false;
         //uses a pangram count to ensure the set of randomized 
         //letters can form a pangram
         int pangramCount = 0;
         int formableWordsIndex = 0;
         sc = new Scanner(fileDict); 
         while(sc.hasNextLine()){
            String line = sc.nextLine();
            if (isPangram(line, letters))
               pangramCount++;
            for (int i=0; i<line.length(); i++){
               if (isin(line.charAt(i), letters) == false)
                  loopBroken = true;
            }
            if (loopBroken == false){
               //if statement used to prevent an index out of bounds error in the array
               if (formableWordsIndex < MAX_FORMABLE){
                  formableWords[formableWordsIndex]=line;
                  formableWordsIndex++;}
               wordsFound++;
            }
            else
               loopBroken = false;
         }
         sc.close();
         if (pangramCount > 0)
            return wordsFound; 
         else 
            return -1;
      }
      catch (FileNotFoundException e) {
         System.err.println("Error reading file!");
         System.exit(1);
         return -1; 
      }
      
   }
   //helper function to determine if a word is a pangram based on the word and 
   //set of letters the word must contain
   public static boolean isPangram(String word, char [] letters){
      for (char letter : letters){
         if(isinString(String.valueOf(letter), word) == false)
            return false;     
      }
      return true;
   }
  
  //returns a set of randomized letters that meets the required conditions  
   public static char[] verifiedRandomizedLetters(){
      while(true){
         char [] letters = generateRandomLetters();
         int numFormableWords = countsFormableWords(letters, DICTIONARY_FILENAME);
         if (numFormableWords >= MIN_FORMABLE && numFormableWords <= MAX_FORMABLE){
            return letters; 
         }
      }
   }

   
   //Complete your warmup step 2 tasks (Section 3.2.2 step 2) here by calling 
   //the requisite functions out of JavaBeeGUI.
   //This function gets called ONCE after the graphics window has been
   //initialized and initGame has been called.
   public static void warmupStep2(){
      //JavaBeeGUI.setGuess("SOPHIE");
      possiblePoints = calculatePossiblePoints(formableWords);
   }     
   
   
   
   //This function gets called EVERY TIME the user types a valid key on the
   //keyboard (letter, enter, or backspace) or clicks one of the hives/buttons 
   //in the game window. Invalid key presses (ex: =, /, ;, etc) are ignored.
   //
   //The key pressed is passed in as a char value.
   public static void reactToKey(char key){
      
   /*    if (key=='E'){
         JavaBeeGUI.wiggleGuess();
         JavaBeeGUI.displayError("WARMUP!");
      }
   */ 
      //System.out.println("reactToKey(...) called! key (int value) = '" + ((int)key) + "'");
      String guess;
      //error is used to keep count if there is an error so incorrect words
      //are prevented from being added to the word bank
      int error = 0;
      guess = JavaBeeGUI.getGuessStr();
      
      if (key == BACKSPACE_KEY)
         guess=guess.substring(0,guess.length()-1);
      
      else if (key == ENTER_KEY){
         
         if (guess.length() < MIN_WORD_LENGTH){
            JavaBeeGUI.wiggleGuess();
            JavaBeeGUI.displayError(ERROR_TOO_SHORT);
            error ++;
         }
         //counter variable used to determine if a guess uses the center letter
         int center_letter_count = 0;
         
         for (char letter_guess : JavaBeeGUI.getGuessArr()){
            
            if (letter_guess == JavaBeeGUI.getYellowHiveChar())
               center_letter_count++;
            
            else if (!isin(letter_guess, JavaBeeGUI.getGrayHiveChars())){
               JavaBeeGUI.wiggleGuess();
               JavaBeeGUI.displayError(ERROR_INVALID_LETTER);
               error ++;
            }
         }     
         if (center_letter_count<1){
            JavaBeeGUI.wiggleGuess();
            JavaBeeGUI.displayError(ERROR_MISSING_CENTER);
            error ++;
         }
         else if (error == 0) {
            for (String word : JavaBeeGUI.getGuessBank()){
               if (guess.equalsIgnoreCase(word)){
                  JavaBeeGUI.wiggleGuess(); 
                  JavaBeeGUI.displayError(ERROR_ALREADY_FOUND);
                  error++;
               } 
            }
            if (error == 0){
               guess = enterKeyCorrect(guess);
            }
         }
      }
      else {
         guess += String.valueOf(key);
         if (guess.length() > MAX_WORD_LENGTH){
            JavaBeeGUI.wiggleGuess();
            JavaBeeGUI.displayError(ERROR_TOO_LONG);
         }
      }
      JavaBeeGUI.setGuess(guess);
      
      
   }   
   //called if the enter key is pressed and there are no previous errors
   //returns an empty guess if the guess is found in the list of formable words
   public static String enterKeyCorrect(String guess){
      if (isinWordArray(guess, formableWords))
         guess = correctWord(guess);
      else {
         JavaBeeGUI.wiggleGuess(); 
         JavaBeeGUI.displayError(ERROR_NOT_WORD);

      }
      return guess;
   }
   //runs if an entered guess is found to be valid, adds the guess to the bank
   //with the corresponding correct points and resets the title based on the updated score
   public static String correctWord(String guess){
      int points = calculatePoints(guess);
      JavaBeeGUI.addToGuessBank(guess, points);
      JavaBeeGUI.setTitle(determineRanking()); 
      guess = "";
      return guess; 
      
   }
   //calculates the points associated with a guess based on the scoring guidelines
   public static int calculatePoints(String word){
      int points = word.length() - ADJUST_FOR_LENGTH_FOR_POINTS;
      if (isPangram(word, JavaBeeGUI.getAllHiveChars())){
         points += PANGRAM_SCORE; 
      }
      return points;
   }
   //determines the current ranking pased on the current score and possible points
   //for the chosen set of letters
   public static String determineRanking(){
      double currentPercent = ((double)JavaBeeGUI.getScore())/possiblePoints;
      int rankingIndex = 0;
      for (int i = 0; i < TITLE_PERCENTS.length; i++){
         if (currentPercent >= TITLE_PERCENTS[i]){
            rankingIndex = i;
         }
      }
      String currentRank = TITLE_NAMES[rankingIndex];
      return currentRank;
   }
   //calculates the possible points based on the array of formable words
   public static int calculatePossiblePoints(String [] formableWords){
      int possiblePoints = 0;
      for (String word : formableWords){
         //uses if and break statement for an array that is not completely full
         if (word==null)
            break;
         possiblePoints += calculatePoints(word);
      }
      return possiblePoints;
   }

   //helper function to determine if a string is in a larger string
   public static boolean isinString(String letter, String list){
      for (int i=0;i<list.length();i++){
         if (letter.equals(list.substring(i,i+1))){
            return true;
         }
      }
      return false;
   }

   //helper function to determine if a character is found in a character array
   public static boolean isin(char letter, char[] array){
      for (char letter_in_array : array){
         if (letter==letter_in_array){
            return true;
         }
      }
      return false;
   }

   //helper function to determine if a string is found in a string array
   public static boolean isinWordArray(String word, String [] array){
      for (String wordInArray : array){
         if (word.equals(wordInArray))
            return true;
      }
      return false;
   }

}
