# MicroJava-Compiler
# MicroJava Compiler

A full compiler for the **MicroJava** programming language, developed as a university project for the **Principles of Programming Languages 1 (PP1)** course at ETF Belgrade. The compiler is implemented in Java and targets the **MicroJava Virtual Machine (MJ VM)**, producing `.obj` bytecode files that can be executed by the MJ runtime.

***

## Overview

The compiler implements all four classic compiler phases:

1. **Lexical Analysis** — tokenizes MicroJava source using a JFlex-generated scanner (`Yylex`)
2. **Syntax Analysis** — parses the token stream using a CUP-generated LALR(1) parser (`MJParser`) and builds an Abstract Syntax Tree (AST)
3. **Semantic Analysis** — traverses the AST to perform type checking, scope resolution, and symbol table management (`SemAnalyzer`)
4. **Code Generation** — walks the AST and emits MicroJava VM bytecode (`CodeGenerator`)

## Project Structure

```
MicroJava-Compiler/
├── src/rs/ac/bg/etf/pp1/
│   ├── ast/                  # Generated AST node classes (CUP -buildtree)
│   ├── util/                 # Utilities (Log4J setup, etc.)
│   ├── Yylex.java            # JFlex-generated lexer
│   ├── MJParser.java         # CUP-generated LALR(1) parser
│   ├── sym.java              # CUP-generated token symbols
│   ├── SemAnalyzer.java      # Semantic analysis & type checking
│   ├── ActParsTraverse.java  # Actual parameter traversal helper
│   └── CodeGenerator.java    # MJ VM bytecode emitter
├── spec/
│   ├── mjlexer.lex           # JFlex lexer specification
│   └── mjparser.cup          # CUP grammar specification
├── lib/
│   ├── JFlex.jar             # Lexer generator
│   ├── cup_v10k.jar          # Parser generator (CUP)
│   ├── mj-runtime-1.1.jar    # MicroJava VM runtime
│   ├── symboltable-1-1.jar   # Symbol table library
│   └── log4j-1.2.17.jar      # Logging
├── test/
│   ├── program.obj           # Compiled output bytecode
│   └── inputs.txt            # VM input for test runs
├── config/                   # Log4J configuration
├── logs/                     # Compiler log output
└── build.xml                 # Apache Ant build script
```

## Compiler Pipeline

```
source.mj
    │
    ▼
[JFlex Lexer]  ──→  token stream
    │
    ▼
[CUP Parser]   ──→  Abstract Syntax Tree (AST)
    │
    ▼
[SemAnalyzer]  ──→  symbol table + type-checked AST
    │
    ▼
[CodeGenerator] ──→  program.obj (MJ VM bytecode)
    │
    ▼
[MJ Runtime]   ──→  program execution
```

## Technologies

| Tool | Role |
|------|------|
| **JFlex** | Lexer generator — produces `Yylex.java` from `mjlexer.lex` |
| **CUP (v10k)** | LALR(1) parser generator — produces `MJParser.java` and AST classes from `mjparser.cup` |
| **MJ Runtime 1.1** | MicroJava VM — executes compiled `.obj` bytecode |
| **Symbol Table 1.1** | ETF-provided symbol table library for scope management |
| **Apache Ant** | Build automation via `build.xml` |
| **Log4J 1.2.17** | Compiler diagnostic logging |

## Prerequisites

- **Java JDK 8+**
- **Apache Ant** (`sudo apt install ant` on Ubuntu)

No other manual installation is needed — all required `.jar` files are included in the `lib/` directory.

## Building

The build pipeline is fully automated via Ant. It runs in sequence: delete generated files → generate lexer → generate parser → fix package references → compile.

```bash
ant compile
```

To run individual stages:

```bash
ant lexerGen     # Generate lexer from spec/mjlexer.lex
ant parserGen    # Generate parser from spec/mjparser.cup
ant compile      # Compile all Java sources
```

## Running a Compiled Program

After compiling a MicroJava source file (producing `test/program.obj`):

**Run with VM input from `test/inputs.txt`:**
```bash
ant runObj
```

**Run in debug mode (with disassembly):**
```bash
ant debugObj
```

**Disassemble `.obj` bytecode only:**
```bash
ant disasm
```

## Example MicroJava Program

```java
program HelloWorld {
    void main() {
        int x;
        x = 5;
        print(x);
    }
}
```

Compile this source through the compiler pipeline to produce `test/program.obj`, then run it with `ant runObj`.

## IDE Setup (Eclipse)

The project includes `.project` and `.classpath` files for direct import into **Eclipse**:

1. `File → Import → Existing Projects into Workspace`
2. Select the repository root
3. Eclipse will auto-configure the classpath with all `lib/` jars

## Author

**Andrej Veličkov**  
ETF Belgrade — Principles of Programming Languages 1 (PP1) course project
