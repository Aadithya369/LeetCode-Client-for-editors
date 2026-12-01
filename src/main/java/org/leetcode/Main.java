package org.leetcode;

import java.io.IOException;
import java.util.Scanner;
import java.nio.file.Files;
import java.io.File;
import java.nio.file.Path;

import org.leetcode.requests.Client;

public class Main {
  static String cookie, csrf;
  public static Boolean SystemReadinessCheck() throws IOException {
    Path cookiePath = Path.of("/home/aadithya/.local/share/nvim/leetcode/cookies.txt");
    Path csrfPath = Path.of("/home/aadithya/.local/share/nvim/leetcode/csrf.txt");
    if (!Files.exists(cookiePath) || !Files.exists(csrfPath)) {
      IO.println("seems like cookies are not present...");
      Scanner sc = new Scanner(System.in, System.getProperty("stdin.encoding"));
      IO.readln("Enter cookie: ");
      IO.readln("Enter csrf: ");
      IO.println("Enter cookie: ");
      IO.println("Enter csrf: ");
      if(cookie == null || csrf == null){
        return false;
      }
      new File("/home/aadithya/.local/share/nvim/leetcode/").mkdir();
      Files.createFile(cookiePath);
      Files.createFile(csrfPath);
      Files.writeString(cookiePath, cookie);
      Files.writeString(csrfPath, csrf);
    }
    else{
      cookie = Files.readString(cookiePath);
      csrf = Files.readString(csrfPath);
    }
    return true;
  }

  public static void main(String[] args) throws IOException, InterruptedException, ClassNotFoundException,
      IllegalAccessException, NoSuchMethodException {
    if(!SystemReadinessCheck()){
      IO.println("system is not ready yet");
      System.exit(1);
    }
    if (args.length == 0) {
      IO.print("provide atleast 1 argument in the command line");
      System.exit(1);
    }
    Client client = new Client(cookie, csrf);
    String response = "";
    switch (args[0]) {
      case "1":
        response = client.getProblemList();
        break;
      case "2":
        response = client.getQuestionOfToday();
        break;
      case "3":
        response = client.getProblem(args[1]);
        break;
      case "4":
        response = client.getNextQuesiton(args[1]);
        break;
      case "5":
        response = client.getPrevQuesiton(args[1]);
        break;
      case "6":
        response = client.getSolvedProblemList();
        break;
      case "7":
        response = client.getRandomQuestion();
        break;
      case "8":
        response = client.getFavoriteList(args[1]);
        break;
      case "9":
        response = client.submitCode(args[1], args[2], args[3], args[4]);
        break;
      case "10":
        response = client.getCodeSnippets(args[1], args[2]);
        break;
      case "11":
        response = client.getExampleTestCases(args[1]);
        break;
      case "12":
        response = client.getListOfLanguages(args[1]);
        break;
      default:
        response = "wrong argument";
    }
    IO.println(response);
  }
}
