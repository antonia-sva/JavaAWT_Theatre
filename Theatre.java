import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class Theatre{

	static ViewerGUI viewer;
	
	public static void main(String[] args){
		new AdminGUI();  //καλεί Admin GUI
		viewer= new ViewerGUI();   //καλεί Viewer GUI
	}
	
	//Κρατήσεις
	static class Reservation{
		String firstName, lastName;
		int seat;
		boolean discount, popCorn, nachos, soda, water;
		
		//Constructor
		public Reservation(String firstName, String lastName, int seat, boolean discount, boolean popCorn, boolean nachos, boolean soda, boolean water){
			this.firstName= firstName;
			this.lastName= lastName;
			this.seat= seat;
			this.discount= discount;
			this.popCorn= popCorn;
			this.nachos= nachos;
			this.soda= soda;
			this.water= water;
		}
		
		public String toString() {
			return  firstName+ ","+ lastName+ ","+ seat+ ","+ discount+ ","+ popCorn+ ","+ nachos+ ","+ soda+ ","+ water;
		}
	}
	
	//Αρχείο Reservation.csv
	static class ReservationFile{
		static final String fileName= "Reservation.csv";
	
		//Φορτώνει στη λίστα
		static ArrayList<Reservation> loadReservations(){
			ArrayList<Reservation> list= new ArrayList<>();
			try{
				File file= new File(fileName);
				//Αν δεν υπάρχει το φτιάχνει
				if(!file.exists()){
					file.createNewFile();
					return list;
				}
	
				BufferedReader br= new BufferedReader(new FileReader(file));
				String line;
				//Διαβάζει κάθε γραμμή
				while((line= br.readLine())!= null){
					String[] p= line.split(",");
	
					if(p.length>= 8){
						list.add(new Reservation(p[0], p[1], Integer.parseInt(p[2]), Boolean.parseBoolean(p[3]), Boolean.parseBoolean(p[4]), Boolean.parseBoolean(p[5]), Boolean.parseBoolean(p[6]), Boolean.parseBoolean(p[7])));
					}
				}
				br.close();
			}catch (Exception e){
				e.printStackTrace();
			}
		return list;
		}
	
		//Γράφει στο αρχείο
		static void saveReservations(ArrayList<Reservation> list){
			try{
				PrintWriter pw= new PrintWriter(new FileWriter(fileName));
	
				for(Reservation r : list){
					pw.println(r.toString());
				}
				pw.close();
	
			}catch(Exception e){
				e.printStackTrace();
			}
		}
	}
	
	//AdminGUI
	static class AdminGUI extends Frame implements ActionListener, ItemListener{
	
		TextField txtFirstName= new TextField(20);
		TextField txtLastName= new TextField(20);
	
		CheckboxGroup tickets= new CheckboxGroup();
		Checkbox normal= new Checkbox("Normal", tickets, true);
		Checkbox discount= new Checkbox("Discount", tickets, false);
	
		Checkbox cbPopCorn= new Checkbox("Pop Corn");
		Checkbox cbNachos= new Checkbox("Nachos");
		Checkbox cbSoda= new Checkbox("Soda");
		Checkbox cbWater= new Checkbox("Water");
	
		java.awt.List seatList= new java.awt.List();
	
		Button btnCreate= new Button("Create");
		Button btnModify= new Button("Modify");
		Button btnDelete= new Button("Delete");
	
		Button btnOK= new Button("OK");
		Button btnCancel= new Button("Cancel");
	
		Label status= new Label("");
	
		String mode= "create";
		ArrayList<Reservation> reservations;
		
		//Constructor
		public AdminGUI(){
			setTitle("Admin");
	
			reservations= ReservationFile.loadReservations();
	
			setSize(900, 500);
			setResizable(false);
			setLayout(new BorderLayout());
	
			Panel main= new Panel(new GridLayout(1, 2));
			Panel left= new Panel(new GridLayout(6, 1));
	
			Panel pAction= new Panel();
			pAction.add(new Label("Choose Action:"));
			pAction.add(btnCreate);
			pAction.add(btnModify);
			pAction.add(btnDelete);
	
			Panel pNames= new Panel(new GridLayout(2, 2));
			pNames.add(new Label("FirstName:"));
			pNames.add(txtFirstName);
			pNames.add(new Label("Lastname:"));
			pNames.add(txtLastName);
	
			Panel pTicket= new Panel(new GridLayout(2, 1));
			pTicket.add(normal);
			pTicket.add(discount);
	
			Panel pFood= new Panel(new GridLayout(2, 2));
			pFood.add(cbPopCorn);
			pFood.add(cbSoda);
			pFood.add(cbNachos);
			pFood.add(cbWater);
	
			Panel pStatus= new Panel(new GridLayout(2, 1));
			pStatus.add(new Label("Status:"));
			pStatus.add(status);
	
			left.add(pAction);
			left.add(pNames);
			left.add(pTicket);
			left.add(new Label("Food Pre-Ordered"));
			left.add(pFood);
			left.add(pStatus);
	
			Panel right= new Panel(new BorderLayout());
			right.add(new Label("Reservations Sits", Label.CENTER), BorderLayout.NORTH);
			right.add(seatList, BorderLayout.CENTER);
	
			Panel buttons= new Panel();
			buttons.add(btnOK);
			buttons.add(btnCancel);
	
			right.add(buttons, BorderLayout.SOUTH);
	
			main.add(left);
			main.add(right);
	
			add(main);
	
			btnDelete.setEnabled(false);
	
			btnCreate.addActionListener(this);
			btnModify.addActionListener(this);
			btnDelete.addActionListener(this);
			btnOK.addActionListener(this);
			btnCancel.addActionListener(this);
			
			seatList.addItemListener(this);
	
			addWindowListener(new WindowAdapter(){
				public void windowClosing(WindowEvent e){
					dispose();
				}
			});
			refreshSeatList();
			setVisible(true);
		}
		
		//Ξαναφτιάχνει λίστα θέσεων
		void refreshSeatList(){
			seatList.removeAll();
	
			if(mode.equals("create")){
				for(int i= 1; i<= 10; i++){
					boolean used= false;
					//Ψάχνει κρατημένες θέσεις
					for(Reservation r : reservations){
						if(r.seat== i) used= true;
					}
					if(!used) seatList.add("" + i); //κενές θέσεις
				}
			} else{
				//όλες οι κρατήσεις
				for(Reservation r : reservations){
					seatList.add(""+ r.seat);
				}
			}
		}
	
		//reset
		void clearFields(){
			txtFirstName.setText("");
			txtLastName.setText("");
			normal.setState(true);
	
			cbPopCorn.setState(false);
			cbNachos.setState(false);
			cbSoda.setState(false);
			cbWater.setState(false);
	
			status.setText("");
		}
	
		//Φορτώνει στοιχεία της λίστας στο GUI
		void loadSeats(){
			//Αν δεν έχει επιλεχθεί θέση
			if(seatList.getSelectedIndex()== -1) return;
			
				int seat= Integer.parseInt(seatList.getSelectedItem());
				//Εμφανίζει στοιχεία στο GUI για την επιλεγμένη θέση 
				for(Reservation r : reservations){
					if(r.seat== seat){
	
						txtFirstName.setText(r.firstName);
						txtLastName.setText(r.lastName);
	
						if(r.discount){
							discount.setState(true);
						}else{
							normal.setState(true);
						}
						cbPopCorn.setState(r.popCorn);
						cbNachos.setState(r.nachos);
						cbSoda.setState(r.soda);
						cbWater.setState(r.water);
					}
				}
		}
		
		//Για εμφάνιση στοιχείων αν γίνει επιλογή θέσης
		public void itemStateChanged(ItemEvent e){
			if(mode.equals("modify")){
				loadSeats();
				btnDelete.setEnabled(true);
		}
	}
	
		//Εκτέλεση κουμπιών
		public void actionPerformed(ActionEvent e){
	
			if(e.getSource()== btnCreate) {
				mode= "create";
				btnDelete.setEnabled(false);
				clearFields();
				refreshSeatList();
			}
	
			if(e.getSource()== btnModify){
				mode= "modify";
				clearFields();
				refreshSeatList();
				btnDelete.setEnabled(true);
			}
	
			if(e.getSource()== btnCancel){
				clearFields();
			}
	
			if(e.getSource()== btnOK){
				if(seatList.getSelectedIndex()== -1) return;
	
				int seat= Integer.parseInt(seatList.getSelectedItem());
				if(mode.equals("create")){
					reservations.add(new Reservation(txtFirstName.getText(), txtLastName.getText(), seat, discount.getState(), cbPopCorn.getState(), cbNachos.getState(), cbSoda.getState(), cbWater.getState()));
	
					ReservationFile.saveReservations(reservations);
					if(Theatre.viewer != null){
						Theatre.viewer.refresh();
					}
					status.setText("Created");
					refreshSeatList();
					clearFields();
				}
	
				if(mode.equals("modify")){
						for(Reservation r : reservations){
							if(r.seat== seat){
								r.firstName= txtFirstName.getText();
								r.lastName= txtLastName.getText();
								r.discount= discount.getState();
								r.popCorn= cbPopCorn.getState();
								r.nachos= cbNachos.getState();
								r.soda= cbSoda.getState();
								r.water= cbWater.getState();
							}
						}
					ReservationFile.saveReservations(reservations);
					if(Theatre.viewer != null){
						Theatre.viewer.refresh();
					}
					status.setText("Modified");
					refreshSeatList();
				}
			}
					
			if(e.getSource()== btnDelete){
				if(seatList.getSelectedIndex()== -1) return;
				
				int seat= Integer.parseInt(seatList.getSelectedItem());
				reservations.removeIf(r->r.seat== seat);
	
				ReservationFile.saveReservations(reservations);
				if(Theatre.viewer != null){
						Theatre.viewer.refresh();
					}
	
				status.setText("Deleted");
				btnDelete.setEnabled(false);
	
				clearFields();
				refreshSeatList();
			}
		}
	}
	
	//ViewerGUI
	static class ViewerGUI extends Frame implements ActionListener{
	
		TextField txtFirstName= new TextField(20);
		TextField txtLastName= new TextField(20);
	
		Label lblDiscount= new Label("No");
		Label lblFood= new Label("No");
	
		Button[] seats= new Button[10];
	
		//Constructor
		public ViewerGUI(){
			setTitle("Viewer");
	
			setSize(500, 500);
			setResizable(false);
			setLayout(new BorderLayout());
	
			Panel center= new Panel(new GridLayout(6, 1));
	
			center.add(new Label("Sits", Label.CENTER));
	
			Panel row1= new Panel(new GridLayout(1, 5));
			Panel row2= new Panel(new GridLayout(1, 5));
	
			for (int i= 0;i < 5; i++){
				seats[i]= new Button(""+ (i+ 1));
				seats[i].addActionListener(this);
				row1.add(seats[i]);
			}
	
			for (int i= 5; i< 10; i++){
				seats[i]= new Button(""+ (i+ 1));
				seats[i].addActionListener(this);
				row2.add(seats[i]);
			}
	
			center.add(row1);
			center.add(row2);
	
			Panel data= new Panel(new GridLayout(4, 2));
			data.add(new Label("FirstName:"));
			data.add(txtFirstName);
			data.add(new Label("Lastname:"));
			data.add(txtLastName);
			data.add(new Label("Discount:"));
			data.add(lblDiscount);
			data.add(new Label("Food:"));
			data.add(lblFood);
	
			txtFirstName.setEditable(false);
			txtLastName.setEditable(false);
	
			center.add(data);
	
			Button close= new Button("Close");
			close.addActionListener(ev-> dispose());
	
			Panel p= new Panel();
			p.add(close);
	
			center.add(p);
	
			add(center);
	
			addWindowListener(new WindowAdapter(){
				public void windowClosing(WindowEvent e){
					dispose();
				}
			});
	
			refreshButtons();
	
			setLocation(900, 0);
			setVisible(true);
		}
		
		//Για ενεργά και ανενεργά κουμπιά θέσεων στο Viewer
		void refreshButtons(){
	
			ArrayList<Reservation> list= ReservationFile.loadReservations();
	
			for(int i= 0; i< 10; i++){
				seats[i].setEnabled(false);
			}
	
			for(Reservation r : list){
				seats[r.seat- 1].setEnabled(true);
			}
		}
		
		//refresh
		public void refresh(){
			
			refreshButtons();
			
			txtFirstName.setText("");
			txtLastName.setText("");
			
			lblDiscount.setText("No");
			lblFood.setText("No");
}
	
		//Στοιχεία για ποια θέση πατήθηκε
		public void actionPerformed(ActionEvent e){
			int seat= Integer.parseInt(((Button)e.getSource()).getLabel());
	
			ArrayList<Reservation> list= ReservationFile.loadReservations();
			for(Reservation r : list){
				if(r.seat== seat){
					txtFirstName.setText(r.firstName);
					txtLastName.setText(r.lastName);
	
					lblDiscount.setText(r.discount? "Yes" : "No");
	
					boolean food=r.popCorn||r.nachos||r.soda||r.water;
					lblFood.setText(food? "Yes" : "No");
				}
			}
		}
	}
}
