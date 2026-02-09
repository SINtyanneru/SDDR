package su.rumishistem.sddr_master.SysLogServer.Type;

import java.net.InetAddress;
import java.time.LocalDateTime;

public class SysLogPacket {
	public final LocalDateTime at;
	public final InetAddress from;
	public final byte[] data;

	public SysLogPacket(InetAddress from, byte[] data) {
		this.at = LocalDateTime.now();

		this.from = from;
		this.data = data;
	}
}
