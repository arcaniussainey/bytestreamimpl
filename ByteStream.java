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

	public int remaining(){return buf.remaining();}
	public int getPosition(){return buf.position();}
	public void setPosition(int ptr){buf.position(ptr);}

	// could pass a flag to getWord for little endian? or just make another method.
}
