package server;

import java.io.IOException;

public class Main {
	
	public static void main(String[] args) {
		try(Logs logs = new Logs()){
			logs.connect("server.log");
			UI ui = new UI(logs);
			ui.helloMessage();
			int port = ui.inputPort();
			String ip = ui.inputIP();
			new Server(port, ui, ip).start();
		} catch (IOException e) {
			System.out.println(e.getMessage());
		} 
	}

}
