// Cassidy Ambrose
// October 20, 2021
// CSIS 3810
import java.util.Scanner;
import java.util.Timer;
import java.util.TimerTask;
import java.io.*; 


public class SharkOS {
	static int memory[] = new int[1024]; // Primary memory
	static String job_queue[] = new String[6]; // Secondary memory
	static int pcb_offset = 7;
	static int job_offset = 32;
	
	// General Timer for OS
	static Timer timer = new Timer();
	static TimerTask OS_task = new TimerTask() { 
		public void run() {
			second++;
			
			if (jobNum < 6){
				String job[] = job_queue[jobNum].split(" ", 2);
				int arrival = Integer.parseInt(job[1]);
				
				if (second == arrival)  {
					System.out.println("Job " + (jobNum + 1) + " is now being loaded into short term queue");
					LOAD_JOBS(job[0]);
					jobNum++;
				}
			}
		}
	};
	static int jobNum = 0;
	static int second = 0;
	
	// Registers (PCB)
	static int ACC; // Accumulator; Number (address or value) in the instruction followed by the opcode
	static int PSIAR; // Address of instruction to be executed; Instruction register that points to NEXT instruction
	static int SAR; // Memory address holding current instruction (read from or write to this)
	static int SDR; // Backup Accumulator; Same value as accumulator (ACC) at all times
	static int TMPR; // Temporary memory address; lags one step behind the current instruction (SAR)
	static int CSIAR; // Points to next instruction to be executed
	
	// Current Process
	static int IR; // Current instruction being executed (striped whitespace)
	static int MIR; // Microinstruction being executed (opcode)
	
	// Initializing SharkOS
	public static void run_SharkOS() {
		QUEUE_JOBS(); // Loading jobs into long-term queue
		runOSTimer(); // Load jobs into memory as they "arrive" through use of timer
		
		
	}
	
	// Job Pool
	// Putting jobs into job queue with timestamp (GOOD)
	public static void QUEUE_JOBS() {
		job_queue[0] = "sharkosprog1.txt 3";
		job_queue[1] = "sharkosprog2.txt 9";
		job_queue[2] = "sharkosprog3.txt 14";
		job_queue[3] = "sharkosprog4.txt 32";
		job_queue[4] = "sharkosprog5.txt 35";
		job_queue[5] = "sharkosprog6.txt 44";
		
		CREATE_PCB();
	}
	
	// Creating PCB for each job in job pool
	public static void CREATE_PCB() { // 1-7, 8-14, 15-21, 22-28, 29-35, 36-42 
		for (int index = 1; index < 37;) { 
			
			for (int p = 0; p < 7; p++) {
				if (p == 0)
					memory[index] = index; // Process ID
				else
					memory[index + p] = 0; // PCB values
			}
			index += pcb_offset; // offset by 7
		}
	}
	
	// Loading program files into memory (FETCH)
	public static void LOAD_JOBS(String job_file) { // 827-859, 860-892, 893-925, 926-958, 959-991, 992-1023
		try {
			Scanner sharkProg = new Scanner(new File(job_file));
			int index = job_offset * (jobNum + 1);
			
			// For testing purposes, all programs do the same thing just with different numbers
			while (sharkProg.hasNextLine()) {
				String data = sharkProg.nextLine();
				//System.out.println("Original Instruction:" + data);
				int numData = CONVERT(data);
				//System.out.println("Converted Instruction:" + numData);
				
				memory[memory.length - index] = numData; // Storing instructions obtained from .txt file into registers
				index--;
			}
			System.out.println("");
			sharkProg.close();
		} catch (FileNotFoundException e) {
			 System.out.println("An error occurred.");
			 e.printStackTrace();
		}
	}
	
	public static int CONVERT(String instruction) { 
		if (instruction.contains("ADD")) // Addition
			instruction = instruction.replace("ADD", "10");
		else if (instruction.contains("SUB")) // Subtraction
			instruction = instruction.replace("SUB", "20");
		else if (instruction.contains("LDI")) // Load Data Immediate (read)
			instruction = instruction.replace("LDI", "30");
		else if (instruction.contains("LDA")) // Load Data Address (read)
			instruction = instruction.replace("LDA", "40");
		else if (instruction.contains("CBR")) // Conditional Branch; target address if false
			instruction = instruction.replace("CBR", "50");
		else if (instruction.contains("BRH")) // Branch; target address if true
			instruction = instruction.replace("BRH", "60");
		else if (instruction.contains("STR")) // Store Data
			instruction = instruction.replace("STR", "70");
		else { // Halt; End of program is reached
			instruction = instruction.replace("HALT", "80");
			return Integer.parseInt(instruction);
		}
		
		instruction = instruction.replaceAll("\\s", ""); // Stripping space
		return Integer.parseInt(instruction);
	}
	
 	public static void runOSTimer() {
		timer.schedule(OS_task, 0, 1000);
	}
	
	public static void main(String[] args) {
		run_SharkOS(); // Running the OS	
	}

}
