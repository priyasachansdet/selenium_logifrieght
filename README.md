# Selenium LogiFreight Automation Framework

![Java](https://img.shields.io/badge/Java-Advanced-orange)
![Selenium](https://img.shields.io/badge/Selenium-WebDriver-green)
![TestNG](https://img.shields.io/badge/TestNG-Framework-blue)
![Maven](https://img.shields.io/badge/Maven-Build-red)
![Jenkins](https://img.shields.io/badge/Jenkins-CI%2FCD-yellow)

## 📌 Overview

End-to-end test automation framework developed for the **LogiFreight Transportation Management System (TMS)** at **Mahindra Logistics Ltd.**

The framework was designed and developed from scratch to automate critical business workflows and provide a scalable, maintainable solution for functional and regression testing.

The framework follows the **Page Object Model (POM)** design pattern and uses reusable utilities, TestNG, Maven, and Selenium WebDriver.

## 🛠️ Tech Stack

| Tool               | Purpose                                    |
| ------------------ | ------------------------------------------ |
| Java               | Programming language                       |
| Selenium WebDriver | Web browser automation                     |
| TestNG             | Test execution and assertions              |
| Maven              | Build and dependency management            |
| Extent Reports     | HTML test reporting                        |
| Jenkins            | CI/CD integration                          |
| JIRA               | Test case and defect management            |
| Git & GitHub       | Version control and source code management |

## ✅ What's Automated

* Bulk LR Creation workflow
* Invoice Assignment workflow
* Invoice Reconciliation
* Customer Charge Revision
* Core TMS regression scenarios
* End-to-end business workflows
* Reusable page-level components and utilities

## 🏗️ Framework Design

The framework follows the **Page Object Model (POM)** approach to improve:

* Code reusability
* Maintainability
* Scalability
* Test readability
* Separation of test logic and UI interactions

## 📁 Framework Structure

```text
selenium_logifreight_automation/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── base/
│   │       │   └── # Base test setup and teardown
│   │       │
│   │       ├── pages/
│   │       │   └── # Page Object Model classes
│   │       │
│   │       └── utils/
│   │           └── # Reusable utilities and helpers
│   │
│   └── test/
│       └── java/
│           └── tests/
│               └── # Test classes organized by module
│
├── src/test/resources/
│   └── # Test resources and configuration files
│
├── testng.xml
├── pom.xml
└── README.md
```

> Update the structure above if your actual project folders differ. The README should always reflect the repository exactly.

## 📊 Impact

* Reduced manual regression cycle time by approximately **60%**
* Improved test execution stability by approximately **40%**
* Increased automation coverage for critical TMS workflows
* Established a reusable automation framework for regression testing

## 📋 Test Execution

Tests can be executed using Maven.

### Run all tests

```bash
mvn clean test
```

### Run a specific TestNG suite

```bash
mvn test -DsuiteXmlFile=testng.xml
```

## 📊 Test Reports

After test execution, **Extent Reports** are generated to provide:

* Test execution status
* Passed/Failed test cases
* Execution duration
* Failure details
* Test-level reporting

## ⚙️ Prerequisites

Before running the framework, make sure the following are installed:

* Java JDK
* Maven
* Git
* Chrome/Edge browser
* Internet/network access to the test environment

Verify Java:

```bash
java -version
```

Verify Maven:

```bash
mvn -version
```

## 🚀 How to Run

### Clone the repository

```bash
git clone https://github.com/priyasachansdet/selenium_logifreight_automation.git
```

### Navigate to the project

```bash
cd selenium_logifreight_automation
```

### Execute the test suite

```bash
mvn clean test
```

## 🔄 CI/CD

The framework can be integrated with **Jenkins** to execute automated regression suites as part of the CI/CD pipeline.

Typical execution flow:

```text
Developer Commit
       ↓
     GitHub
       ↓
    Jenkins
       ↓
   Maven Build
       ↓
 Selenium Tests
       ↓
  TestNG Execution
       ↓
  Extent Reports
```

## 📌 Key Features

* Page Object Model architecture
* Reusable Selenium components
* TestNG-based test execution
* Maven-based project management
* HTML test reporting using Extent Reports
* CI/CD integration with Jenkins
* Modular test organization
* Regression test automation
* Maintainable and scalable framework design

## 👩‍💻 Author

**Priya Sachan**

QA Automation Engineer | SDET

GitHub: [priyasachansdet](https://github.com/priyasachansdet)
