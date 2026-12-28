# Practice Problem: Tic-Tac-Toe REST API

**Suggested time:** 60 minutes (core), +15 minutes (stretch)
**Stack:** Java 21, Spring Boot 3.5, Maven

You are given a Spring Boot skeleton for a 3x3 tic-tac-toe game. Players take turns placing marks
through the API. **After every move, the API must determine whether that move won the game.**
Complete the model, service and controller so that all tests in `src/test` pass.

## 1. REST endpoints

Implement the following in `TicTacToeController`. The four endpoint methods are already stubbed
with their mappings and `ResponseEntity` return types. Each returns `501 Not Implemented` until you
fill in the body. Keep the signatures as they are.

| Method | Path | Behaviour | Success | Errors |
|---|---|---|---|---|
| `POST` | `/games` | Creates a new game | `201 Created`, `Location: /games/{id}`, body = new game | – |
| `GET` | `/games` | Returns all games, using `findAll()` | `200 OK`, JSON array | – |
| `GET` | `/games/{id}` | Returns one game, using `findById(id)` | `200 OK` | `404 Not Found` if no such game |
| `POST` | `/games/{id}/move/{row}/{col}` | Calls `move(String id, int row, int col)` in the service, places the next player's mark and returns the updated game | `200 OK` | `404 Not Found` if no such game; `400` for an invalid move (stretch) |

**All endpoints must return `ResponseEntity`.**

## 2. Sample requests and responses

All samples below were produced by the reference solution. `id` values are random UUIDs, and the
order of JSON fields does not matter. Everything else must match.

### 2.1 Create a game: `POST /games`

There is no request body.

```http
POST /games
```

```http
HTTP/1.1 201 Created
Location: /games/f718e9e0-59d1-4225-813b-5a3d686baf38
Content-Type: application/json

{
  "id": "f718e9e0-59d1-4225-813b-5a3d686baf38",
  "board": ["...", "...", "..."],
  "nextPlayer": "X",
  "lastMove": null,
  "status": "IN_PROGRESS",
  "winner": null,
  "winningLine": null
}
```

### 2.2 Make a move: `POST /games/{id}/move/{row}/{col}`

There is no request body. `row` and `col` are 0–2, with `0/0` the top-left cell. The player is not
in the URL: X always moves first, and turns alternate. Every successful call returns `200 OK` with
the whole updated game.

**A move that does not win.** X takes the centre:

```http
POST /games/f718e9e0-59d1-4225-813b-5a3d686baf38/move/1/1
```

```json
{
  "id": "f718e9e0-59d1-4225-813b-5a3d686baf38",
  "board": ["...", ".X.", "..."],
  "nextPlayer": "O",
  "lastMove": { "player": "X", "row": 1, "col": 1, "winningMove": false },
  "status": "IN_PROGRESS",
  "winner": null,
  "winningLine": null
}
```

**O's reply.** O takes the top-left corner:

```http
POST /games/f718e9e0-59d1-4225-813b-5a3d686baf38/move/0/0
```

```json
{
  "id": "f718e9e0-59d1-4225-813b-5a3d686baf38",
  "board": ["O..", ".X.", "..."],
  "nextPlayer": "X",
  "lastMove": { "player": "O", "row": 0, "col": 0, "winningMove": false },
  "status": "IN_PROGRESS",
  "winner": null,
  "winningLine": null
}
```

**A winning move.** After X 0/2 and O 2/2, X plays 2/0 and completes the diagonal from top-right
to bottom-left:

```http
POST /games/f718e9e0-59d1-4225-813b-5a3d686baf38/move/2/0
```

```json
{
  "id": "f718e9e0-59d1-4225-813b-5a3d686baf38",
  "board": ["O.X", ".X.", "X.O"],
  "nextPlayer": null,
  "lastMove": { "player": "X", "row": 2, "col": 0, "winningMove": true },
  "status": "X_WON",
  "winner": "X",
  "winningLine": [[0, 2], [1, 1], [2, 0]]
}
```

**A draw.** After 8 moves with no line, X fills the last cell and it still makes no line:

```http
POST /games/7bd19c9a-6db4-422b-baba-12e935add256/move/2/2
```

```json
{
  "id": "7bd19c9a-6db4-422b-baba-12e935add256",
  "board": ["XOX", "XOO", "OXX"],
  "nextPlayer": null,
  "lastMove": { "player": "X", "row": 2, "col": 2, "winningMove": false },
  "status": "DRAW",
  "winner": null,
  "winningLine": null
}
```

### 2.3 Error responses

| Request | Status | Body |
|---|---|---|
| `GET /games/does-not-exist` | `404 Not Found` | empty |
| `POST /games/does-not-exist/move/0/0` | `404 Not Found` | empty |
| `POST /games/{id}/move/1/1` when 1/1 is already taken (stretch) | `400 Bad Request` | empty |
| `POST /games/{id}/move/3/0`, outside the board (stretch) | `400 Bad Request` | empty |
| `POST /games/{id}/move/0/1` after the game is won or drawn (stretch) | `400 Bad Request` | empty |

The getters on `TicTacToeGame` produce this JSON. Do not rename them.

## 3. Game rules

- The board is 3x3. X always moves first, then the players alternate.
- A player wins by filling a whole **row**, **column** or **diagonal** with their mark.
- `lastMove.winningMove` is `true` only for the move that completed the line.
- If all 9 cells are filled and nobody has a line, `status` is `DRAW`. A line completed on the 9th
  move is a **win**, not a draw.
- `status` is one of `IN_PROGRESS`, `X_WON`, `O_WON`, `DRAW`.
- `nextPlayer` and `winner` are `null` when they don't apply: `nextPlayer` once the game is over,
  and `winner` while in progress or after a draw.

**Hint:** a move can only complete a line that passes through the cell just played. You don't
need to scan the whole board: check that cell's row, its column and, if the cell is on one, a
diagonal.

## 4. Service layer

Implement `TicTacToeService`:

- `TicTacToeGame create()` creates a game with a unique id (a UUID is fine) and stores it in memory.
- `List<TicTacToeGame> findAll()`
- `Optional<TicTacToeGame> findById(String id)`
- `TicTacToeGame move(String id, int row, int col)` throws `GameNotFoundException` if the id is
  unknown.

## 5. Stretch (tests tagged `stretch`)

- `POST /games/{id}/move/{row}/{col}` returns `400` when:
  - the cell is outside the board, or already taken (`TicTacToeGame.move` throws
    `IllegalArgumentException`)
  - the game is already won or drawn (`IllegalStateException`)
- A rejected move must not use up the player's turn.
- `winningLine`: the three `[row, col]` cells of the winning line, in order (left to right, or top
  to bottom), e.g. `[[0, 2], [1, 1], [2, 0]]`. It is `null` if nobody has won.

## Running the tests

```bash
mvn test                              # everything
mvn test -DexcludedGroups=stretch     # core requirements only
mvn test -Dtest=TicTacToeGameTest     # one class
```

## Things graders commonly check

- The `Location` header is **exactly** `/games/{id}`, not an absolute URL.
- Unknown ids return 404 from **both** `GET /games/{id}` and the move endpoint, not a 500.
- Return types are `ResponseEntity<...>`. `TicTacToeControllerContractTest` checks the return type
  of every endpoint.
- The controller delegates to the service (`create`, `findAll`, `findById`, `move`). The tests mock
  the service and verify the calls.
- All 4 directions are tested: row, column, diagonal **and** anti-diagonal (top-right to
  bottom-left).
- A win on the 9th move is `X_WON`, not `DRAW`.
