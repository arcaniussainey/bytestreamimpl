public class MainProject {
	public static void main(String[] args){
		byte[] data = {0x01, 0x02, (byte)0xff, (byte)0x80};
		ByteStream stream = new ByteStream(data);
		System.out.println(stream.getWord());
		System.out.println(stream.getByte()); // should be 255, not -1
		stream.setPosition(0);
		System.out.println(Long.toHexString(stream.getDWord(true)));
		stream.setPosition(2);
		System.out.println(stream.getWord());
		stream.setPosition(0);
		ByteStream sub = stream.getStream(2);
		System.out.println(sub.getWord());
		System.out.println(stream.peekByte());
	}
}
