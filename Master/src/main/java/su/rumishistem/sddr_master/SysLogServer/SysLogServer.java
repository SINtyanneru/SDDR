package su.rumishistem.sddr_master.SysLogServer;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.ArrayBlockingQueue;

import su.rumishistem.sddr_master.SysLogServer.Type.SysLogPacket;

public class SysLogServer {
	private ArrayBlockingQueue<SysLogPacket> queue = new ArrayBlockingQueue<>(100000);

	public SysLogServer(int udp_port, int tcp_port) {
		//UDP
		new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					udp(udp_port);
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
		}).start();

		//TCP
		new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					tcp(tcp_port);
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
		}).start();

		receive();
	}

	public void udp(int port) throws IOException {
		DatagramSocket syslog_socket = new DatagramSocket(port);
		byte[] buffer = new byte[65535];

		while (true) {
			DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
			syslog_socket.receive(packet);
			queue.offer(new SysLogPacket(
				packet.getAddress(),
				Arrays.copyOf(packet.getData(), packet.getLength())
			));
		}
	}

	public void tcp(int port) throws IOException {
		ServerSocket server = new ServerSocket(port);
		while (true) {
			Socket session = server.accept();
			InputStream in = session.getInputStream();
			ByteArrayOutputStream baos = new ByteArrayOutputStream();

			try {
				byte[] buffer = new byte[8192];
				int length;
				while ((length = in.read(buffer)) != -1) {
					baos.write(buffer, 0, length);
				}

				queue.offer(new SysLogPacket(session.getInetAddress(), baos.toByteArray()));
			} finally {
				baos.close();
				in.close();
				session.close();
			}
		}
	}

	public void receive() {
		while (true) {
			try {
				SysLogPacket packet = queue.take();
				String log = new String(packet.data, StandardCharsets.UTF_8);

				//<がないならSysLogじゃない
				if (!log.startsWith("<")) continue;

				int pri = Integer.parseInt(log.substring(1, log.indexOf('>')));
				int facility_code = pri / 8;
				int serverity_level = pri % 8;

				System.out.println(packet.from.getHostAddress() + "から、ファシリティ「"+facility_code+"」 レベル「"+serverity_level+"」");
				System.out.println(log);
			} catch (InterruptedException ex) {
				return;
			} catch (Exception ex) {
				continue;
			}
		}
	}
}
