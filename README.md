# Engineering Internship Prompt

## Overview
This project builds a table displaying total wins in head-to-head matchups from a JSON file containing each team’s win–loss record against every opponent. 

---

## Language Choice
I chose Java because I completed an object-oriented programming course last semester and feel 
comfortable designing solutions using classes and methods.

The JSON input is parsed using the Jackson library. While I had minimal prior experience with Jackson, I researched its usage before implementing the solution. 
Jackson’s ability to map JSON directly into nested `Map` and object structures made it a good fit and kept the parsing logic simple and readable.

I also wrote JUnit tests to validate the shape of the returned matrix, correct placement of headers and 
diagonal values, correct win values for head-to-head matchups, and successful parsing from a JSON file. Testing helped ensure correctness while
keeping the core logic working correctly.

---

## Data Structure Decisions
The input data is hierarchical, meaning that each team has its opponents, and each opponent has a win–loss record. 
A nested `Map<String, Map<String, Record>>` aligns directly with this structure, allows quick data access, and minimizes unnecessary data transformation.

The output is returned as a `List<List<String>>`, which directly represents a row-by-row matrix. 
This structure is easy to iterate over, easy to test, and avoids coupling the logic to a specific presentation 
format such as console output or HTML.

---

## Class Design
The `H2HTable` class encapsulates all core logic. A simple `Record` class represents wins (`W`) and losses (`L`) 
against an opponent and mirrors the JSON structure for deserialization.

The matrix-building method extracts and sorts team abbreviations to ensure consistent ordering, constructs a header row, and 
iterates over all team matchups. The diagonal is represented by `"--"`, and each cell contains the row team’s wins against the 
column team. This method performs no I/O so it has no side effects, making it easy to test and reuse.

File handling is separated into a dedicated method that resolves the JSON path in a way that works 
both in IntelliJ and the terminal, parses the input using Jackson, and delegates matrix construction to the core 
logic. The `main` method serves only as an application boundary, handling arguments and errors while intentionally avoiding 
any printing or formatting.

---