package su.rumishistem.sddr_master;

import su.rumishistem.sddr_master.SysLogServer.SysLogServer;

public class Main {
	public static void main(String[] args) {
		System.out.println("SDDR");

		SysLogServer syslog_server = new SysLogServer(514, 514);
	}
}
