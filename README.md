# ByteStream

Four bytes are enough to get into quite a bit of trouble with signed arithmetic in Java.

```text
offset    0    1    2    3
byte     01   02   ff   80
```

Follow the cursor through [MainProject.java](MainProject.java) with
`javac *.java && java MainProject`. The fourth column is what gets printed.

| Start | Read | End | Output |
| ---: | --- | ---: | ---: |
| 0 | `getWord()` | 2 | 258 |
| 2 | `getByte()` | 3 | 255 |
| 0 | `getDWord(true)` in hex | 4 | 80ff0201 |
| 2 | `getWord()` | 4 | 65408 |
| 0 | `getStream(2)`, then read a word from the copy | 2 | 258 |
| 2 | `peekByte()` | 2 | 255 |

The jumps in the first column are explicit calls to `setPosition`. Passing
`true` puts the low byte first. Notice that the high bit of the resulting
double word is set. Even after masking each byte with `0xff`, we'd get a
negative number if we assembled the result in a signed 32-bit integer.
[ByteStream.java](ByteStream.java) widens the words to `long` before shifting.

There's a less visible property worth keeping when adding another read.
If we ask for a word with one byte left, the read throws
`BufferUnderflowException` and that last byte is still ours to read.
