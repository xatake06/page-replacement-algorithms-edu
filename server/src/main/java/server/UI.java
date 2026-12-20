package server;

import java.util.Scanner;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class UI {
	
	private final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
	
	private Logs logs;
	
	UI(Logs logs){
		this.logs = logs;
	}
	
	private void printlnFormatted(String message) {
		System.out.println("[" + LocalTime.now().format(TIME_FORMATTER) + "] " + message);
	}
	
	public void helloMessage() {
		printlnFormatted("Серверная часть приложения для моделирования и анализа алгоритма замены страниц.");
		printlnFormatted("Выполнена студентом: Филипповым Глебом Васильевичем 443 группы.");
		printlnFormatted("Версия: " + AppConfig.getVersion());
	}
	public String inputIP() {
	    @SuppressWarnings("resource")
	    Scanner scanner = new Scanner(System.in);
	    while (true) {
	        printlnFormatted("Введите айпи: ");
	        String input = scanner.nextLine().trim();
	        if (!input.matches("^[0-9a-fA-F:.]+$")) {
	            printlnFormatted("Ошибка, введите правильный айпи!");
	            continue; 
	        }
	        if (input.contains(".") && !input.contains(":") && input.split("\\.").length != 4) {
	            printlnFormatted("Ошибка, введите правильный айпи!");
	            continue;
	        }

	        try {
	            InetAddress.getByName(input);
	            return input;
	        } catch (UnknownHostException e) {
	            printlnFormatted("Ошибка, введите правильный айпи!");
	        }
	    }
	}

	public int inputPort() {
		@SuppressWarnings("resource")
		Scanner scanner = new Scanner(System.in);
		while(true) {
			printlnFormatted("Введите порт для прослушивания (1024-49151): ");
			String input = scanner.nextLine().trim();
			try {
				int port = Integer.parseInt(input);
				if (port >= 1024 && port <= 49151) {
					return port;
				}
				printlnFormatted("Порт должен быть в диапазоне 1024-49151!");
			} catch (NumberFormatException e) {
				printlnFormatted("Ошибка, введите целое число!");
			}
		}
	}
	public void log(String message) {
		printlnFormatted("[INFO] " + message);
		logs.write("[" + LocalTime.now().format(TIME_FORMATTER) + "] [INFO] " + message);
	}
	public void logError(String message) {
		printlnFormatted("[ERROR] " + message);
		logs.write("[" + LocalTime.now().format(TIME_FORMATTER) + "] [ERROR] " + message);
	}
}
