# Feature Generation

## Used By

- BDDAgent.agent.md

## Objective

Generate business-readable Cucumber Feature Files from requirements, user stories, workflows, and acceptance criteria.

## Input

- Requirement Document
- User Stories
- Business Workflow
- Acceptance Criteria

## Generate

### Feature

Generate feature description using business language.

### Background

Include common preconditions.

### Scenarios

Generate:

- Positive Scenarios
- Negative Scenarios
- Boundary Scenarios

### Scenario Outline

Generate reusable data-driven scenarios.

### Examples Table

Generate realistic test data.

### Data Table

Generate Cucumber DataTables where applicable.

## Rules

- Follow Gherkin Syntax
- Use Given, When, Then, And
- Business-readable language
- Avoid implementation details
- Reusable scenarios
- Avoid duplicate coverage

## Output

- Feature File
- Scenario
- Scenario Outline
- Examples Table
- DataTable
- Feature Summary

## Quality Checks

- Gherkin syntax valid
- Positive coverage present
- Negative coverage present
- Boundary coverage present
- No duplicate scenarios