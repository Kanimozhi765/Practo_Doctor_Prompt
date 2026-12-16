# Step Definition Generation

## Used By

- BDDAgent.agent.md

## Objective

Generate reusable Step Definition mappings for Feature Files.

## Input

- Feature File
- Gherkin Steps

## Generate

### Step Definitions

- Given
- When
- Then
- And

### Mappings

Map Feature steps to Page Object methods.

## Rules

- Reuse existing steps
- Avoid duplicate step definitions
- Keep business logic out of steps
- Call only Page Object methods

## Output

- Step Definition Classes
- Step Mapping Report

## Quality Checks

- All steps mapped
- No duplicate steps
- Reusable implementation
- Follows BDD standards