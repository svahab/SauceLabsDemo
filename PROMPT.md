# Original Prompt

From the uploaded test case sheet, create selenium java code inside Maven project name "SauceLabsProject" with TestNG @Test Annotations, DataProvider. The framework should be like, all pages should be under com.saucelabs.pages, BaseTest class should contain driver lifecycle with @BeforeMethod and @AfterMethod for quit driver

```
src/main/java
  -> com.saucelabs.pages
       - LoginPage.class
```

and all tests should be under com.saucelabs.tests

```
src/test/java
  -> com.saucelabs.tests
       - BaseTest.class
       - LoginTest.class
```

and ScreenshotUtil, DataProvider class, TestListener classes should be under Utils package

```
src/test/java
  -> utils
       - ScreenshotUtil.class
       - DataProvider.class
       - TestListener.class
```

and use Dynamic waits like explicit waits instead of static waits

commit and push the above prompt and SauceLabsProject into my Github repository name "Human-AI-Automation-Framework"
