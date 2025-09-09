import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.Arrays;

import javax.swing.JPanel;

import TrafficSim.Car;
import TrafficSim.CrossRoad;
import TrafficSim.EndPoint;
import TrafficSim.Lane;
import TrafficSim.RoadSegment;
import TrafficSim.Simulator;
import java.awt.Color;

/**
 * @author Jiri Vesely A18B0348P
 *
 * Ridici trida aplikace. 
 */
public class DrawingPanel extends JPanel{
	/**
	 * minimalni X-pozice simulace
	 */
	public static double minPositionX=Integer.MAX_VALUE;
	/**
	 * minimalni Y-pozice simulace
	 */
	public static double minPositionY=Integer.MAX_VALUE;

	/**
	 * maximalni X-pozice simulace
	 */
	public static double maxPositionX=Integer.MIN_VALUE;
	/**
	 * maximalni Y-pozice simulace
	 */
	public static double maxPositionY=Integer.MIN_VALUE;

	/**
	 * potrebny pocet pixelu, ktery je nutny pridat na jednu stranu pro vodorovne vycentrovani simulace
	 */
	public static double windowMezeraX = 0;
	/**
	 * potrebny pocet pixelu, ktery je nutny pridat na jednu stranu pro svisle vycentrovani simulace
	 */
	public static double windowMezeraY = 0;

	/**
	 * meritko
	 */
	public static double scale = 0;

	/**
	 * puvodni trasformace Graphics2D
	 */
	public static AffineTransform puvodniTransformace;
	
	/**
	 * referencni pormenna simulatoru
	 */
	public static Simulator sim = Hlavni.sim;
	
	/**
	 * cas v sekundach o ktery se ma posunout simulace
	 */
	public static double time;
	
	/**
	 * nastavi promenou time a posune simulaci o zadany cas
	 * @param t cas v milisekundach
	 */
	public static void setTime(long t)
	{
		time=t/1000.0;
		sim.nextStep(time);
	}
	
	/**
	 * nastavy minimalni a maximalni rozmery simulace
	 */
	public void computeModelDimensions() 
	{
		RoadSegment[] roads = sim.getRoadSegments();
		
		for(int i = 0;i<roads.length;i++)
		{
			//System.out.println(" "+roads[i].getStartPosition()+" az do "+roads[i].getEndPosition());

			//minimalni hodnoty
			if(roads[i].getStartPosition().getX() < minPositionX)
				minPositionX = roads[i].getStartPosition().getX();
			if(roads[i].getStartPosition().getY() < minPositionY)
				minPositionY = roads[i].getStartPosition().getY();
			if(roads[i].getEndPosition().getX() < minPositionX)
				minPositionX = roads[i].getEndPosition().getX();
			if(roads[i].getEndPosition().getY() < minPositionY)
				minPositionY = roads[i].getEndPosition().getY();
			
			//maximalni hodnoty
			if(roads[i].getStartPosition().getX() > maxPositionX)
				maxPositionX = roads[i].getStartPosition().getX();
			if(roads[i].getStartPosition().getY() > maxPositionY)
				maxPositionY = roads[i].getStartPosition().getY();
			if(roads[i].getEndPosition().getX() > maxPositionX)
				maxPositionX = roads[i].getEndPosition().getX();
			if(roads[i].getEndPosition().getY() > maxPositionY)
				maxPositionY = roads[i].getEndPosition().getY();
			
		}
		
		//System.out.println("minX:"+minPositionX+" minY:"+minPositionY+" maxX:"+maxPositionX+" maxY:"+maxPositionY);
	}
	
	/**
	 * prepocte rozmery simulace na rozmery okna
	 * @param width sirka okna
	 * @param height vyska okna
	 */
	public void computeModel2WindowTransformation(int width, int height)
	{
		computeModelDimensions();
		
		double xScale = width/Math.abs(maxPositionX-minPositionX);
		double yScale = height/Math.abs(maxPositionY-minPositionY);
		
		scale = xScale<yScale?xScale:yScale;
		
		windowMezeraY= (height - (maxPositionY*scale) - (minPositionY*scale))/2;
		windowMezeraX= (width - (maxPositionX*scale) - (minPositionX*scale))/2;
		
		
		//System.out.println("scale"+scale+" mezeraX:"+windowMezeraX+" mezeraY:"+windowMezeraY);
	}
	
	/**
	 * prepocte zadane souradnice simulace na souradnice okna
	 * @param m souradnice simulace
	 * @return souradnice okna
	 */
	public Point2D model2window(Point2D m)
	{	//puvodni souradnice * koeficient prevodu + pripadne odsazeni, aby byl model vycentrovan
		Point2D nove = new Point2D.Double(m.getX()*scale+windowMezeraX, this.getHeight()-(m.getY()*scale+windowMezeraY));
		return nove;
	}
	
	/**
	 * vykresli auto
	 * @param 				position pozice predku auta
	 * @param orientation 	uhel v radianech
	 * @param lenght		delka auta
	 * @param width			sirka auta
	 * @param g				referencni promenna tridy Graphics2D
	 */
	public void drawCar(Point2D position, double orientation, int lenght, int width, Graphics2D g)
	{
		g.setTransform(puvodniTransformace);
		Point2D zadek = model2window(new Point2D.Double(position.getX()-lenght,position.getY()));
		Point2D predek = model2window(new Point2D.Double(position.getX(),position.getY()));
		
		Line2D line = new Line2D.Double(zadek, predek);
		
		double stredX = model2window(position).getX();
		double stredY = model2window(position).getY();
		
		g.rotate(-orientation,stredX,stredY);
		g.setStroke(new BasicStroke(Math.abs(width)));
		
		g.setColor(Color.blue);
		
		g.draw(line);
		//System.out.println("Xauta:"+zadek.getX()+" Yauta:"+zadek.getY()+" Xauta:"+predek.getX()+" Yauta:"+predek.getY()+" orientation:"+orientation);
	}
	
	/**
	 * vykresli pruh
	 * @param start		zacatek pruhu
	 * @param end		konec pruhu
	 * @param size		sirka pruhu
	 * @param g			referencni promenna tridy Graphics2D
	 */
	public void drawLane(Point2D start, Point2D end, int size, Graphics2D g)
	{
		Line2D line = new Line2D.Double(start, end);
		Stroke puvodniStroke = g.getStroke();
		BasicStroke sirka = new BasicStroke((int)Math.abs(size),BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND);
		g.setStroke(sirka);
		g.setColor(Color.gray);
		g.draw(line);
		g.setStroke(puvodniStroke);
		
		/*
 		g.setColor(Color.black);
		g.draw(line);
		*/
	}

	/**
	 * Spocita souradnice pruhu v silnici a vrati je v 3rozmernem poli.
	 * @param road			silnice typu RoadSegment
	 * @return				Vraci 3rozmerne pole. V prvnim rozmeru je index pruhu a ve druhem je priznak zda je se jedna o pruh smerem dopredu[0]/dozadu[1] a ve tretim jsou souradnice pruhu -> zacatek[0]/konec[1]. Pokud se vrazi souradnice pruhu smerem dozadu, potr je index roven -1 nasobku indexu pruhu.
	 */
	public Point2D[][][] getLanePositions(RoadSegment road) 
	{
		//System.out.println(road.getId());
		Point2D[][][]pruhy;
		
		int maxCountOfLanes = Integer.MIN_VALUE;
		
		if(road.getForwardLanesCount()>maxCountOfLanes)
			maxCountOfLanes=road.getForwardLanesCount();
		if(road.getBackwardLanesCount()>maxCountOfLanes)
			maxCountOfLanes=road.getBackwardLanesCount();
		
		pruhy = new Point2D[maxCountOfLanes+1][2][2];	//dopredu/dozadu  zacatek/konec
			
			double Vx = road.getStartPosition().getX() - road.getEndPosition().getX();
			double Vy = road.getStartPosition().getY() - road.getEndPosition().getY();
			
			double V2x = -Vy;
			double V2y = Vx;
			
			double d = Math.sqrt(V2x*V2x+V2y*V2y);
			double V3x = V2x/d;
			double V3y = V2y/d;
			
			double odsazeni =0;
			
//System.out.println("road.getForwardLanesCount()"+road.getForwardLanesCount()+"road.getBackwardLanesCount()"+road.getBackwardLanesCount());

			for(int i=1;i<=road.getForwardLanesCount();i++)
			{
				double nextStartX = road.getStartPosition().getX() + V3x * odsazeni;
				double nextStartY = road.getStartPosition().getY() + V3y * odsazeni;
				double nextEndX = road.getEndPosition().getX() + V3x * odsazeni;
				double nextEndY = road.getEndPosition().getY() + V3y * odsazeni;

				pruhy[i][0][0] = model2window(new Point2D.Double(nextStartX,nextStartY));
				pruhy[i][0][1] = model2window(new Point2D.Double(nextEndX,nextEndY));
				
				odsazeni += road.getLaneWidth();
			}
				odsazeni = road.getLaneSeparatorWidth()+road.getLaneWidth();
			for(int i=1;i<=road.getBackwardLanesCount();i++)
			{
				//System.out.println("odsazeni"+odsazeni);
				double nextStartX = road.getStartPosition().getX() - V3x * odsazeni;
				double nextStartY = road.getStartPosition().getY() - V3y * odsazeni;
				double nextEndX = road.getEndPosition().getX() - V3x * odsazeni;
				double nextEndY = road.getEndPosition().getY() - V3y * odsazeni;

				pruhy[i][1][0] = model2window(new Point2D.Double(nextStartX,nextStartY));
				pruhy[i][1][1] = model2window(new Point2D.Double(nextEndX,nextEndY));
				
				odsazeni += road.getLaneWidth();
			}
		//System.out.println("road.getLaneSeparatorWidth():"+road.getLaneSeparatorWidth()+" road.getLaneWidth():"+road.getLaneWidth());
		//System.out.println(pruhy.length+Arrays.deepToString(pruhy));
		return pruhy;
	}
	
	/**
	 * vykresli segment silnice
	 * @param road		silnice typu RoadSegment
	 * @param g			referencni promenna tridy Graphics2D
	 */
	public void drawRoadSegment(RoadSegment road, Graphics2D g)
	{	
		double sirkaPruhu = road.getLaneWidth()*scale;
		
		Point2D[][][] pruhy;
		pruhy = getLanePositions(road);
		//System.out.println(pruhy.length+Arrays.deepToString(pruhy));
		for(int i = 1;i<=road.getForwardLanesCount();i++)
		{
			drawLane(pruhy[i][0][0],pruhy[i][0][1],(int)sirkaPruhu,g);
		}
		for(int i = 1;i<=road.getBackwardLanesCount();i++)
		{
			drawLane(pruhy[i][1][0],pruhy[i][1][1],(int)sirkaPruhu,g);
		}
		/*
		g.setColor(Color.black);
		g.drawLine((int)model2window(road.getStartPosition()).getX(),(int) model2window(road.getStartPosition()).getY(),(int)model2window( road.getEndPosition()).getX(), (int)model2window(road.getEndPosition()).getY());
		*/
	}
	
	/**
	 * vykresli krizovatku typu CrossRoad
	 * @param cr	krizovatka typu CrossRoad
	 * @param g		referencni promenna tridy Graphics2D
	 */
	public void drawCrossRoad(CrossRoad cr, Graphics2D g)
	{
		RoadSegment[] roads = cr.getRoads();
		Point2D[][][][] pruhy;
		int maxIdSilnice = Integer.MIN_VALUE;
		int[] roadEnds;
		int maxCountOfLanes = Integer.MIN_VALUE;
		
		for(int i =0;i<roads.length;i++)
		{
			if(roads[i]==null)
				continue;

			
			
			if(roads[i].getForwardLanesCount()>maxCountOfLanes)
				maxCountOfLanes=roads[i].getForwardLanesCount();
			if(roads[i].getBackwardLanesCount()>maxCountOfLanes)
				maxCountOfLanes=roads[i].getBackwardLanesCount();
			
			String stringId;
			int poziceZavorka;

			stringId=roads[i].getId();
			poziceZavorka = stringId.lastIndexOf('(');
			if(poziceZavorka==-1)
				System.out.println("!!NASTALA CHYBA PRI HLEDANI ID SILNICE!!");
			int idRoad = Integer.parseInt(stringId.substring(poziceZavorka+1, stringId.length()-1));
			
			if(maxIdSilnice<idRoad)
				maxIdSilnice=idRoad;
		}
		
		roadEnds = new int[maxIdSilnice+1];
		
//System.out.println("maxPocetPruhuDopredu:"+maxPocetPruhuDopredu+" maxPocetPruhuDozadu:"+maxPocetPruhuDozadu+" roads.length:"+roads.length+" maxIdSilnice:"+maxIdSilnice);

		pruhy = new Point2D[roads.length+100][maxCountOfLanes+1][2][2];
		
		for(int i =0;i<roads.length;i++)
		{
			if(roads[i]==null)
			continue;

			String stringId;
			int poziceZavorka;

			stringId=roads[i].getId();
			poziceZavorka = stringId.lastIndexOf('(');
			if(poziceZavorka==-1)
				System.out.println("!!NASTALA CHYBA PRI HLEDANI ID SILNICE!!");
			int idRoad = Integer.parseInt(stringId.substring(poziceZavorka+1, stringId.length()-1));
			
			//System.out.println("idfor:"+i+" idsilnice:"+idRoad+" stringId:"+stringId);
			
			pruhy[idRoad] = getLanePositions(roads[i]);
			
			EndPoint[] ends = cr.getEndPoints();

			if(ends[i]==EndPoint.START) 
			{
				roadEnds[idRoad]=0;
			}
			else
			{
				roadEnds[idRoad]=1;
			}
			
			//System.out.println("pruhyDopredu["+i+"].length:"+pruhyDopredu[i].length+" silnice:"+roads[i].getId());	
		}
	
		
		Lane[] lanes = cr.getLanes();		
		for(int i =0;i<lanes.length;i++)
		{
			double sirkaPruhu = lanes[i].getStartRoad().getLaneWidth() * scale;
			Point2D start;
			Point2D end;

			String stringId;
			int poziceZavorka;

			stringId=lanes[i].getStartRoad().getId();
			poziceZavorka = stringId.lastIndexOf('(');
			if(poziceZavorka==-1)
				System.out.println("!!NASTALA CHYBA PRI HLEDANI ID SILNICE!!");
			int idStartRoad = Integer.parseInt(stringId.substring(poziceZavorka+1, stringId.length()-1));
			
			stringId=lanes[i].getEndRoad().getId();
			poziceZavorka = stringId.lastIndexOf('(');
			if(poziceZavorka==-1)
				System.out.println("!!NASTALA CHYBA PRI HLEDANI ID SILNICE!!");
			int idEndRoad = Integer.parseInt(stringId.substring(poziceZavorka+1, stringId.length()-1));
			
			/*
			System.out.println("startRoad:"+idStartRoad+" endRoad:"+idEndRoad+" lanes[i].getStartLaneNumber():"+lanes[i].getStartLaneNumber()+" lanes[i].getEndLaneNumber():"+lanes[i].getEndLaneNumber());
			
			System.out.println("\t\tze silnice: "+lanes[i].getStartRoad());
			System.out.println("\t\tz pruhu: "+lanes[i].getStartLaneNumber());
			System.out.println("\t\tna silnici: "+lanes[i].getEndRoad());
			System.out.println("\t\tna pruh: "+lanes[i].getEndLaneNumber());
			*/
			
			if(lanes[i].getStartLaneNumber()>0)
				start = pruhy[idStartRoad][lanes[i].getStartLaneNumber()][0][roadEnds[idStartRoad]];
			else
				start = pruhy[idStartRoad][(-1)*lanes[i].getStartLaneNumber()][1][roadEnds[idStartRoad]];

			if(lanes[i].getEndLaneNumber()>0)
				end = pruhy[idEndRoad][lanes[i].getEndLaneNumber()][0][roadEnds[idEndRoad]];
			else
				end = pruhy[idEndRoad][(-1)*lanes[i].getEndLaneNumber()][1][roadEnds[idEndRoad]];
			
			
			drawLane(start,end,(int)sirkaPruhu,g);
		
		}
	}
	
	/**
	 * vykresli vsechny soucasti simulace (silnice, krizovatky, auta)
	 * @param sim		referencni pormenna simulatoru		
	 * @param g			referencni pormenna tridy Graphics2D
	 */
	public void drawTrafficState(Simulator sim, Graphics2D g)
	{		
		RoadSegment[] roads = sim.getRoadSegments();
		for(int i = 0;i<roads.length;i++)
		{
			drawRoadSegment(roads[i],g);
		}
		
		CrossRoad[] cross = sim.getCrossroads();
		for(int i = 0;i<cross.length;i++)
		{
			drawCrossRoad(cross[i],g);
		}
		
		Car[] cars = sim.getCars();
		for(int i = 0;i<cars.length;i++)
		{
			drawCar(cars[i].getPosition(),cars[i].getOrientation(),(int)cars[i].getLength(),(int)(3*scale),g);
		}
	}
	
	/**
	 * prekryta metoda JFrame - zajistuje vykresleni na platno
	 * @param g			referencni promenna tridy Graphics2D
	 */
	public void paintComponent(Graphics g){

		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
		puvodniTransformace = g2.getTransform();
		
		computeModel2WindowTransformation(this.getWidth(),this.getHeight());
		
		drawTrafficState(sim, g2);
		
	}

}
