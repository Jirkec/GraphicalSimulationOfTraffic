import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;
import javax.swing.Timer;

import TrafficSim.Simulator;

/**
 * 
 * @author Jiri Vesely A18B0348P
 * Hlavni trida aplikace
 */
public class Hlavni {

	/**
	 * referencni pormenna simulatoru
	 */
	public static Simulator sim = new Simulator();	
	
	public static void main(String[] args) {

		// Vypis existujicich scenaru
		String[] scenarios = sim.getScenarios();
		
		int indexScenare = 0;
		if(args.length>0)
			indexScenare=Integer.parseInt(args[0]);
		
		System.out.println(scenarios[indexScenare]);
		sim.runScenario(scenarios[indexScenare]);
		
		JFrame frame = new JFrame();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		//frame.setLocationRelativeTo(null);
		
		DrawingPanel panel = new DrawingPanel();
		panel.setPreferredSize(new Dimension(800, 800));
		
		frame.add(panel);

		Timer t = new Timer(100, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent arg0) {
				panel.setTime(100);
				panel.repaint();
			}});
		t.start();
		
		frame.pack();
		
		frame.setVisible(true);
		
	}

}
