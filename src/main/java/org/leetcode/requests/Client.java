package org.leetcode.requests;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.leetcode.dto.FavoriteList;
import org.leetcode.dto.LearningContextResponse;
import org.leetcode.dto.ProblemsetQuestionListV2;
import org.leetcode.dto.QuestionDetailResponse;
import org.leetcode.dto.QuestionOfToday;
import org.leetcode.dto.RandomQuestion;
import org.leetcode.dto.SolvedProblemList;
import org.leetcode.dto.SubmissionDetail;
import org.leetcode.queries.Queries;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Client
 */
public class Client {
  String leetRootDir = ".local/share/nvim/leetcode/";
  String cookie, csrf;
  StringBuilder res = new StringBuilder();
  ObjectMapper objectMapper = new ObjectMapper();
  ProblemsetQuestionListV2 problemsetQuestionListV2;

  public Client(String cookie, String csrf) {
    this.cookie = cookie;
    this.csrf = csrf;
  }

  private String getResponse(String POSTBody) {
    try (HttpClient client = HttpClient.newBuilder().build()) {

      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create("https://leetcode.com/graphql"))
          .header("content-type", "application/json")
          .header("Cookie", cookie)
          .header("x-csrftoken", csrf)
          .header("Origin", "https://leetcode.com/")
          .header("Referer", "https://leetcode.com/problemset/")
          .header("User-Agent", "Mozilla/5.0 (X11; Linux x86_64; rv:160.0) Gecko/20100101 Firefox/160.0")
          .POST(HttpRequest.BodyPublishers.ofString(POSTBody))
          .build();

      HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
      if (response.statusCode() == 400) {
        IO.println(response.statusCode());
        IO.println("make sure the cookies are valid and set correctly");
        System.exit(1);
      }
      return String.valueOf(response.body());
    } catch (Exception e) {
      return String.valueOf(e.getStackTrace());
    }
  }

  private String getjsoupResponse(String title) throws IOException {
    Document doc = Jsoup.connect("https://leetcode.com/problems/" + title + "/description")
        .header("content-type", "application/json")
        .header("Cookie", cookie)
        .header("x-csrftoken", csrf)
        .header("Origin", "https://leetcode.com/")
        .header("Referer", "https://leetcode.com")
        .header("User-Agent", "Mozilla/5.0 (X11; Linux x86_64; rv:160.0) Gecko/20100101 Firefox/160.0")
        .get();
    Element meta = doc.selectFirst("meta[name=description]");
    return Parser.unescapeEntities(meta.attr("content"), false);
  }

  @SuppressWarnings("unused")
  private String getjsoupResponseForAURL(String url) throws IOException {
    Document doc = Jsoup.connect("https://leetcode.com" + url)
        .header("content-type", "application/json")
        .header("Cookie", cookie)
        .header("x-csrftoken", csrf)
        .header("Origin", "https://leetcode.com/")
        .header("Referer", "https://leetcode.com/problemset/")
        .header("User-Agent", "Mozilla/5.0 (X11; Linux x86_64; rv:160.0) Gecko/20100101 Firefox/160.0")
        .get();
    Element meta = doc.selectFirst("meta[name=description]");
    return Parser.unescapeEntities(meta.attr("content"), false);

  }

  private String sendSubmitRequest(String problemTitleSlug, String POSTBody) {
    try (HttpClient client = HttpClient.newBuilder().build();) {

      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create("https://leetcode.com/" + "problems/" + problemTitleSlug + "/submit/"))
          .header("content-type", "application/json")
          .header("Cookie", cookie)
          .header("x-csrftoken", csrf)
          .header("Origin", "https://leetcode.com/")
          .header("Referer",
              "https://leetcode.com/problems/" + problemTitleSlug)
          .header("User-Agent", "Mozilla/5.0 (X11; Linux x86_64; rv:160.0) Gecko/20100101 Firefox/160.0")
          .POST(HttpRequest.BodyPublishers.ofString(POSTBody))
          .build();

      HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
      JsonNode jsonNode = new ObjectMapper().readTree(response.body());
      if (response.statusCode() == 400) {
        IO.println(response.statusCode());
        IO.println("make sure the cookies are valid and set correctly");
        System.exit(1);
      }
      return jsonNode.get("submission_id").toString();
    } catch (Exception e) {
      return String.valueOf(e.getStackTrace());
    }
  }

  public String getSubmissionInformation(String submissionId, String problemTitleSlug)
      throws IOException, InterruptedException {
    try (HttpClient client = HttpClient.newBuilder().build()) {

      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create("https://leetcode.com/submissions/detail/" + submissionId + "/v2/check/"))
          .header("content-type", "application/json")
          .header("Cookie", cookie)
          .header("x-csrftoken", csrf)
          .header("Origin", "https://leetcode.com/")
          .header("Referer",
              "https://leetcode.com/problems/" + problemTitleSlug + "submissions/" + submissionId + "/")
          .header("User-Agent", "Mozilla/5.0 (X11; Linux x86_64; rv:160.0) Gecko/20100101 Firefox/160.0")
          .build();
      TimeUnit.SECONDS.sleep(2);

      HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
      if (response.statusCode() == 400) {
        IO.println(response.statusCode());
        IO.println("invalid cookies");
        System.exit(1);
      }
      return response.body();
    }
  }

  public String getProblemList() throws IOException {
    Path path = Path.of(System.getProperty("user.home")).resolve(leetRootDir).resolve("problemList.txt");
    if (Files.exists(path)) {
      return Files.readString(path);
    }
    for (int i = 0; i < 50; i++) {
      problemsetQuestionListV2 = objectMapper
          .readValue(getResponse(Queries.getProblemsetQuestionListV2(i * 100)), ProblemsetQuestionListV2.class);

      problemsetQuestionListV2.getData().getProblemsetQuestionListV2().getQuestions().stream()
          .forEach(x -> res.append(x.getQuestionFrontendId() + ".").append(x.getTitle()).append("\n"));
    }
    Files.createFile(path);
    Files.writeString(path, res.toString());
    return Files.readString(path);
  }

  public String getSolvedProblemList() throws IOException {
    Path path = Path.of(System.getProperty("User.home")).resolve(leetRootDir).resolve("solvedProblemList.txt");
    if (Files.exists(path)) {
      return Files.readString(path);
    }
    SolvedProblemList solvedProblemList = objectMapper
        .readValue(getResponse(Queries.getSolvedProblems()), SolvedProblemList.class);
    solvedProblemList.getData().getProblemsetQuestionListV2().getQuestions()
        .forEach(x -> res.append(x.getTitle()).append("\n"));

    Files.createFile(path);
    Files.writeString(path, res);
    return Files.readString(path);
  }

  public String getRandomQuestion() throws IOException {
    RandomQuestion randomQuestion = objectMapper.readValue(getResponse(Queries.getRandomQuesiton()),
        RandomQuestion.class);
    Path path = Path.of(System.getProperty("user.name")).resolve(leetRootDir).resolve("questions/")
        .resolve(randomQuestion.getData().getRandomQuestionV2().getTitleSlug() + ".txt");
    if (Files.exists(path)) {
      return Files.readString(path);
    }
    Files.createFile(path);
    Files.writeString(path, getjsoupResponse(randomQuestion.getData().getRandomQuestionV2().getTitleSlug()));
    return Files.readString(path);
  }

  public String getPrevQuesiton(String currentQuestion) throws IOException {
    LearningContextResponse learningContextResponse = objectMapper
        .readValue(getResponse(Queries.getLearningContext(currentQuestion)), LearningContextResponse.class);
    Path path = Path.of(System.getProperty("user.home")).resolve(leetRootDir).resolve("questions/").resolve(
        learningContextResponse.getData().getLearningContextV2().getPreviousQuestion().getTitleSlug() + ".txt");
    if (Files.exists(path)) {
      return Files.readString(path);
    }
    Files.createFile(path);
    Files.writeString(path, getjsoupResponse(
        learningContextResponse.getData().getLearningContextV2().getPreviousQuestion().getTitleSlug()));
    return learningContextResponse.getData().getLearningContextV2().getPreviousQuestion().getTitleSlug();
  }

  public String getNextQuesiton(String currentQuestion) throws IOException {
    LearningContextResponse learningContextResponse = objectMapper.readValue(
        getResponse(Queries.getLearningContext(currentQuestion)),
        LearningContextResponse.class);
    Path path = Path.of(System.getProperty("user.home")).resolve(leetRootDir).resolve("problems/")
        .resolve(learningContextResponse.getData().getLearningContextV2().getNextQuestion().getTitleSlug());
    if (Files.exists(path)) {
      return Files.readString(path);
    }
    Files.createFile(path);
    Files.writeString(path,
        getjsoupResponse(learningContextResponse.getData().getLearningContextV2().getNextQuestion().getTitleSlug()));
    return Files.readString(path);
  }

  public String getQuestionOfToday() throws IOException {
    QuestionOfToday questionOfToday = objectMapper.readValue(getResponse(Queries.getQuestionOfToday()),
        QuestionOfToday.class);
    Path path = Path.of(System.getProperty("user.home")).resolve(leetRootDir).resolve("problems/")
        .resolve(questionOfToday.getData().getActiveDailyCodingChallengeQuestion().getLink().split("/")[2] + ".txt");
    if (Files.exists(path)) {
      return Files.readString(path);
    }
    String fileName = questionOfToday.getData().getActiveDailyCodingChallengeQuestion().getLink().split("/")[2];
    Files.createFile(path);
    Files.writeString(path, getjsoupResponse(fileName));
    return Files.readString(path);
  }

  public String getProblem(String title) throws IOException {
    Path path = Path.of(System.getProperty("user.home")).resolve(leetRootDir).resolve("problems/");
    if (Files.exists(path)) {
      return Files.readString(path);
    }
    Files.createFile(path);
    Files.writeString(path, getjsoupResponse(title));
    return Files.readString(path);
  }

  public String getFavoriteList(String listName) {
    FavoriteList favouriteList = objectMapper.readValue(getResponse(Queries.getFavoriteList(listName)),
        FavoriteList.class);
    favouriteList.getData().getFavoriteQuestionList().getQuestions()
        .forEach(x -> res.append(x.getTitle()).append("\n"));
    //
    return res.toString();
  }

  public String submitCode(String lang, String id, String titleSlug, String fileName)
      throws IOException, InterruptedException {
    String submissionId = getSubmissionId(lang, id, titleSlug, fileName);
    String result = getSubmissionInformation(submissionId, titleSlug);
    ObjectMapper objectMapper = new ObjectMapper();
    SubmissionDetail submissionDetail = objectMapper.readValue(result, SubmissionDetail.class);
    return submissionDetail.getStatus_msg();

  }

  public String getSubmissionId(String lang, String id, String titleSlug, String fileName) throws IOException {
    try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
      StringBuilder sb = new StringBuilder();
      String line;
      while ((line = br.readLine()) != null) {
        sb.append(line).append(System.lineSeparator());
      }

      // Escape backslashes, quotes, and newlines so it forms valid JSON
      String escapedCode = sb.toString()
          .replace("\\", "\\\\")
          .replace("\"", "\\\"")
          .replace("\n", "\\n")
          .replace("\t", "\\t")
          .replace("\r", "\\r");

      return String.valueOf(sendSubmitRequest(titleSlug, Queries.getSubmissionID(lang, id, escapedCode)));
    }
  }

  public String getCodeSnippets(String titleSlug, String langSlug) {
    QuestionDetailResponse questionDetailResponse = objectMapper
        .readValue(getResponse(Queries.getQuestionDetail(titleSlug)), QuestionDetailResponse.class);

    questionDetailResponse.getData().getQuestion().getCodeSnippets().stream()
        .filter(x -> x.getLangSlug().equals(langSlug)).forEach(x -> res.append(x.getCode()));

    return res.toString();
  }

  public String getExampleTestCases(String titleSlug) {
    QuestionDetailResponse questionDetailResponse = objectMapper
        .readValue(getResponse(Queries.getQuestionDetail(titleSlug)), QuestionDetailResponse.class);

    questionDetailResponse.getData().getQuestion().getExampleTestcaseList().stream().forEach(x -> res.append(x));

    return res.toString();
  }

  public String getListOfLanguages(String titleSlug) {
    QuestionDetailResponse questionDetailResponse = objectMapper
        .readValue(getResponse(Queries.getQuestionDetail(titleSlug)), QuestionDetailResponse.class);

    questionDetailResponse.getData().getLanguageList().stream().forEach(x -> res.append(x.getName()).append("\n"));

    return res.toString();
  }
}
