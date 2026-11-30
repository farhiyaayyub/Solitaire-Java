# Card files for the panel demonstration

These are actual input files read by `CardFileLoader`, not example output. Open a file in IntelliJ, point out its
contents, then run the matching command from the project root.

| Resource | What to show | Expected result |
| --- | --- | --- |
| input.txt | Four lines of 13 cards, all distinct | Accepted: the game is played |
| duplicate.txt | H-A at line 1 and again at the end of line 4 | Duplicate card H-A on line 4 |
| invalid.txt | Z-K on line 1 | Unknown suit Z |
| invalid-rank.txt | D-15 on line 1 | Unknown rank 15 |
| invalid-format.txt | D2 without a hyphen | Invalid format D2 |
| incomplete.txt | Only four cards | Expected 52 cards, found 4 |

## Show one case

```powershell
./run.ps1 deck=duplicate.txt
```

The bare file name is looked up in this folder. An explicit path works too:

```powershell
./run.ps1 deck=card-files/input.txt shuffle=none
```

`shuffle=none` deals the file's order exactly; add `draw=3` for Draw 3.

## Run all cases

```powershell
./demo-validation.ps1
```

The seventh case deliberately names a missing file. It has no resource file because its purpose is to show the
missing-file error.

## Explain the logic

Read file -> split tokens -> check the suit-rank format -> match the enum values -> reject duplicates with a
HashSet -> require 52 unique cards -> create the Deck.

Checking stops at the first error, and the error names the line. A missing file ends with exit code 1 and invalid
card data with exit code 2, which the demo script checks.
