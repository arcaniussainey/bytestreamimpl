import java.nio.ByteBuffer;

/**
 * Essentially a wrapper for reading values from a series of bytes.
 * I want to be able to read either one byte or multiple bytes without
 * the calling code having to keep track of where we are in the array.
 *
 * For a 16 bit value (assuming high byte first), ie:
 *      00000001 00000010
 *      00000001 00000000  (first byte shifted)
 *   OR 00000000 00000010
 *      00000001 00000010 = 258
 *
 * We need to mask out the upper bits when converting a byte to an int,
 * as Java's byte type is signed.
 */
public class ByteStream {
	ByteBuffer buf;

	ByteStream(byte[] data){
		this.buf = ByteBuffer.wrap(data);
	}

	public int getByte(){
		return this.buf.get() & 0xff;
	}

	public int getWord(){
		// make sure we can read both bytes before moving our pointer.
		if (remaining() < 2){throw new java.nio.BufferUnderflowException();}
		int high = getByte();
		int low = getByte();
		return (high << 8) | low;
	}

	public int peekByte(){return buf.get(buf.position()) & 0xff;}

	public ByteStream getStream(int len){
		if (len < 0 || len > remaining()){throw new java.nio.BufferUnderflowException();}
		byte[] data = new byte[len];
		buf.get(data);
		return new ByteStream(data);
		// could make a slice instead if we want the two streams to refer to the same bytes
	}

	public int remaining(){return buf.remaining();}
	public int getPosition(){return buf.position();}
	public void setPosition(int ptr){buf.position(ptr);}

	public int getWord(boolean LH_first){
		if (!LH_first){return getWord();}
		if (remaining() < 2){throw new java.nio.BufferUnderflowException();}
		int low = getByte();
		int high = getByte();
		return (high << 8) | low;
	}

	public long getDWord(boolean LH_first){
		if (remaining() < 4){throw new java.nio.BufferUnderflowException();}
		long a = getWord(LH_first);
		long b = getWord(LH_first);
		// can't shift an int by 32 to make it unsigned. Use a long from the start.
		return LH_first ? (b << 16) | a : (a << 16) | b;
	}
}
