package server;

import java.io.IOException;

public class Main {
	
	public static void main(String[] args) {
		try(Logs logs = new Logs()){
			logs.connect("server.log");
			UI ui = new UI(logs);
			ui.helloMessage();
			int port = ui.inputPort();
			new Server(port, ui).start();
		} catch (IOException e) {
			System.out.println(e.getMessage());
		} 
	}

}
