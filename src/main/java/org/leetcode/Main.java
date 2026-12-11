package org.leetcode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.leetcode.requests.Client;

import tools.jackson.databind.ObjectMapper;

record Creds(String csrf, String cookie) {
  public Creds(String csrf, String cookie) {
    this.csrf = csrf;
    this.cookie = cookie;
  }
}

public class Main {
  static String cookie, csrf;

  public static Boolean SystemReadinessCheck() throws IOException {
    Creds creds;
    ObjectMapper objectMapper = new ObjectMapper();
    Path cookiePath = Path.of(System.getProperty("user.home")).resolve(".local/share/nvim/leetcode/cookies.json");
    if (!Files.exists(cookiePath)) {
      IO.println("seems like cookies are not present...");
      cookie = IO.readln("Enter cookie: ");
      csrf = IO.readln("Enter csrf: ");
      if (cookie == null || csrf == null) {
        return false;
      }
      creds = new Creds(csrf, cookie);
      Files.createDirectories(cookiePath.getParent());
      objectMapper.writeValue(Files.createFile(cookiePath), creds);
    } else {
      creds = objectMapper.readValue(cookiePath, Creds.class);
      cookie = creds.cookie();
      csrf = creds.csrf();
    }
    if (!Files.exists(Path.of(System.getProperty("user.home")).resolve(".local/share/nvim/leetcode/problems/"))) {
      Files.createDirectories(Path.of(System.getProperty("user.home")).resolve(".local/share/nvim/leetcode/problems/"));
    }
    return true;
  }

  public static void main(String[] args) throws IOException, InterruptedException, ClassNotFoundException,
      IllegalAccessException, NoSuchMethodException {
    if (!SystemReadinessCheck()) {
      IO.println("something went wrong :(");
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
