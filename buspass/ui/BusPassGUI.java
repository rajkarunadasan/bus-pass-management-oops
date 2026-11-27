package buspass.ui;

import buspass.model.*;
import buspass.service.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.Logger;

/**
 * EVENT HANDLING & AWT GUI (CO6):
 * Demonstrates Frame, Label, Button, TextField, Checkbox, CheckboxGroup,
 * Choice, List, TextArea, GridLayout, CardLayout, and all 6 Event Listeners:
 * ActionListener, ItemListener, FocusListener, KeyListener, MouseListener, TextListener.
 */
public class BusPassGUI extends Frame implements ActionListener, ItemListener,
        FocusListener, KeyListener, MouseListener, TextListener {

    private final PassRepository repo;
    private final Logger logger = PassLogger.getLogger();

    // CardLayout management
    private final CardLayout cardLayout = new CardLayout();
    private final Panel cardContainer = new Panel(cardLayout);

    // Navigation buttons
    private final Button navIssueBtn = new Button("1. Issue Pass");
    private final Button navViewBtn = new Button("2. View & Search");
    private final Button navValidateBtn = new Button("3. Validate & Stats");

    // Issue Pass Card components
    private final TextField nameField = new TextField(20);
    private final TextField ageField = new TextField(6);
    private final Choice routeChoice = new Choice();
    private final TextField monthsField = new TextField("3", 6);
    private final CheckboxGroup typeGroup = new CheckboxGroup();
    private final Checkbox studentCb = new Checkbox("Student (50% Off)", typeGroup, true);
    private final Checkbox generalCb = new Checkbox("General (10% Off 6+m)", typeGroup, false);
    private final Label farePreviewLbl = new Label("Estimated Fare: Rs. 450.00");
    private final Label charCountLbl = new Label("Name length: 0 chars");
    private final Button issueBtn = new Button("Issue Pass");
    private final Button saveBtn = new Button("Save File");
    private final Button loadBtn = new Button("Load File");
    private final Button simThreadBtn = new Button("Run Thread Demo");

    // View & Search Card components
    private final TextField searchField = new TextField(22);
    private final List passList = new List(10, false);

    // Validate & Analytics Card components
    private final TextField validateIdField = new TextField(10);
    private final TextField couponField = new TextField("50", 8);
    private final Button validateBtn = new Button("Validate Pass");
    private final Button collectionsBtn = new Button("Show Collections Summary");

    // Shared Output & Status Bar
    private final TextArea consoleArea = new TextArea(7, 65);
    private final Label statusBar = new Label("Ready | TCE Bus Pass Management System (AWT Event Handling)");

    public BusPassGUI(PassRepository repo) {
        super("TCE Bus Pass Management System - 22IT321 OOPS Mini Project");
        this.repo = repo;

        setSize(760, 580);
        setLayout(new BorderLayout(8, 8));
        setBackground(new Color(242, 246, 250));

        // 1. TOP NAVIGATION BAR
        Panel topBar = new Panel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        topBar.setBackground(new Color(24, 58, 99));
        for (Button b : new Button[]{navIssueBtn, navViewBtn, navValidateBtn}) {
            b.setBackground(new Color(235, 242, 252));
            b.addActionListener(this);
            b.addMouseListener(this);
            topBar.add(b);
        }
        add(topBar, BorderLayout.NORTH);

        // Populate route dropdown
        for (Route r : repo.getRoutes()) {
            routeChoice.add(r.toString());
        }

        // 2. CARD 1: ISSUE PASS (GridLayout)
        Panel issueCard = new Panel(new BorderLayout(8, 8));
        Panel formGrid = new Panel(new GridLayout(7, 2, 10, 8));

        formGrid.add(new Label("Passenger Name:"));
        formGrid.add(nameField);
        formGrid.add(new Label("Name Status (TextListener):"));
        formGrid.add(charCountLbl);
        formGrid.add(new Label("Passenger Age:"));
        formGrid.add(ageField);
        formGrid.add(new Label("Select TCE Bus Route:"));
        formGrid.add(routeChoice);
        formGrid.add(new Label("Duration (1-12 Months):"));
        formGrid.add(monthsField);
        formGrid.add(new Label("Pass Category:"));
        Panel radioPanel = new Panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        radioPanel.add(studentCb);
        radioPanel.add(generalCb);
        formGrid.add(radioPanel);
        formGrid.add(new Label("Live Fare Preview (ItemListener):"));
        farePreviewLbl.setForeground(new Color(16, 94, 48));
        farePreviewLbl.setFont(new Font("Dialog", Font.BOLD, 13));
        formGrid.add(farePreviewLbl);

        Panel actionPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        for (Button b : new Button[]{issueBtn, saveBtn, loadBtn, simThreadBtn}) {
            b.addActionListener(this);
            b.addMouseListener(this);
            actionPanel.add(b);
        }

        issueCard.add(formGrid, BorderLayout.CENTER);
        issueCard.add(actionPanel, BorderLayout.SOUTH);

        // 3. CARD 2: VIEW & LIVE SEARCH
        Panel viewCard = new Panel(new BorderLayout(6, 6));
        Panel searchTop = new Panel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchTop.add(new Label("Live Search (KeyListener - Name/Route/ID):"));
        searchTop.add(searchField);
        viewCard.add(searchTop, BorderLayout.NORTH);
        viewCard.add(passList, BorderLayout.CENTER);

        // 4. CARD 3: VALIDATE & COLLECTIONS
        Panel validateCard = new Panel(new GridLayout(4, 2, 10, 10));
        validateCard.add(new Label("Enter Pass ID:"));
        validateCard.add(validateIdField);
        validateCard.add(new Label("Coupon Discount (Rs.):"));
        validateCard.add(couponField);
        validateCard.add(validateBtn);
        validateCard.add(collectionsBtn);
        validateCard.add(new Label("Note:"));
        validateCard.add(new Label("Overloaded calculateFare(coupon) applied."));

        validateBtn.addActionListener(this);
        collectionsBtn.addActionListener(this);
        validateBtn.addMouseListener(this);
        collectionsBtn.addMouseListener(this);

        // Assemble CardLayout Container
        cardContainer.add(issueCard, "ISSUE");
        cardContainer.add(viewCard, "VIEW");
        cardContainer.add(validateCard, "VALIDATE");
        add(cardContainer, BorderLayout.CENTER);

        // 5. BOTTOM OUTPUT CONSOLE & STATUS BAR
        Panel bottomPanel = new Panel(new BorderLayout(4, 4));
        consoleArea.setEditable(false);
        consoleArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statusBar.setBackground(new Color(224, 232, 240));
        bottomPanel.add(consoleArea, BorderLayout.CENTER);
        bottomPanel.add(statusBar, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        // Register remaining Event Listeners
        routeChoice.addItemListener(this);
        studentCb.addItemListener(this);
        generalCb.addItemListener(this);

        nameField.addTextListener(this);
        monthsField.addTextListener(this);

        nameField.addFocusListener(this);
        ageField.addFocusListener(this);
        monthsField.addFocusListener(this);
        validateIdField.addFocusListener(this);

        ageField.addKeyListener(this);
        monthsField.addKeyListener(this);
        searchField.addKeyListener(this);
        passList.addMouseListener(this);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logger.info("AWT GUI closed by user.");
                dispose();
            }
        });

        updateFarePreview();
        refreshPassList("");
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation((screen.width - getWidth()) / 2, (screen.height - getHeight()) / 2);
        setVisible(true);
    }

    private void updateFarePreview() {
        try {
            int rIdx = routeChoice.getSelectedIndex();
            int m = Integer.parseInt(monthsField.getText().trim());
            if (rIdx >= 0 && m >= 1 && m <= 12) {
                double baseFare = repo.getRoutes().get(rIdx).getFare() * m;
                double finalFare = studentCb.getState()
                        ? baseFare * 0.5
                        : (m >= 6 ? baseFare * 0.9 : baseFare);
                farePreviewLbl.setText("Estimated Fare: Rs. " + String.format("%.2f", finalFare));
            } else {
                farePreviewLbl.setText("Months must be 1 to 12");
            }
        } catch (NumberFormatException ex) {
            farePreviewLbl.setText("Enter valid numeric months");
        }
    }

    private void refreshPassList(String keyword) {
        passList.removeAll();
        ArrayList<Pass> matches = repo.searchPasses(keyword);
        for (Pass p : matches) {
            passList.add(p.toString());
        }
    }

    // 1. ActionListener
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == navIssueBtn) {
            cardLayout.show(cardContainer, "ISSUE");
            statusBar.setText("Card switched: Issue New Bus Pass");
        } else if (src == navViewBtn) {
            refreshPassList(searchField.getText());
            cardLayout.show(cardContainer, "VIEW");
            statusBar.setText("Card switched: View & Live Search Issued Passes");
        } else if (src == navValidateBtn) {
            cardLayout.show(cardContainer, "VALIDATE");
            statusBar.setText("Card switched: Validate Pass & Collections Analytics");
        } else if (src == issueBtn) {
            try {
                String name = nameField.getText();
                int age = Integer.parseInt(ageField.getText().trim());
                int rIdx = routeChoice.getSelectedIndex();
                int months = Integer.parseInt(monthsField.getText().trim());
                int type = studentCb.getState() ? 1 : 2;

                Pass issued = repo.issuePass(name, age, rIdx, months, type);
                consoleArea.append("ISSUED -> " + issued.toString() + "\n");
                statusBar.setText("Pass #" + issued.getId() + " issued successfully!");
                nameField.setText("");
                ageField.setText("");
                refreshPassList("");
            } catch (NumberFormatException ex) {
                consoleArea.append("INPUT ERROR: Enter valid integers for Age and Months.\n");
            } catch (InvalidPassException ex) {
                consoleArea.append("VALIDATION ERROR: " + ex.getMessage() + "\n");
            }
        } else if (src == saveBtn) {
            try {
                PassFileManager.savePasses(repo.getPasses(), "passes_data.txt");
                consoleArea.append("FILE SAVED: " + repo.getPasses().size()
                        + " records written to passes_data.txt\n");
            } catch (IOException ex) {
                consoleArea.append("FILE ERROR: " + ex.getMessage() + "\n");
            }
        } else if (src == loadBtn) {
            try {
                int loaded = PassFileManager.loadPasses(repo, "passes_data.txt");
                refreshPassList("");
                consoleArea.append("FILE LOADED: " + loaded
                        + " records restored via StringTokenizer.\n");
            } catch (IOException ex) {
                consoleArea.append("FILE ERROR: " + ex.getMessage() + "\n");
            }
        } else if (src == simThreadBtn) {
            runMultithreadDemo();
        } else if (src == validateBtn) {
            try {
                int id = Integer.parseInt(validateIdField.getText().trim());
                double coupon = Double.parseDouble(couponField.getText().trim());
                Pass validPass = repo.validatePassById(id);
                consoleArea.append("VALID PASS #" + validPass.getId()
                        + " | Holder: " + validPass.getPassenger().getName()
                        + " | Standard Fare: Rs." + validPass.calculateFare()
                        + " | With Rs." + coupon + " Coupon: Rs."
                        + validPass.calculateFare(coupon) + "\n");
            } catch (NumberFormatException ex) {
                consoleArea.append("INPUT ERROR: Enter numeric Pass ID and Coupon.\n");
            } catch (InvalidPassException ex) {
                consoleArea.append("VALIDATION ERROR: " + ex.getMessage() + "\n");
            }
        } else if (src == collectionsBtn) {
            consoleArea.append("--- COLLECTIONS ANALYTICS ---\n");
            consoleArea.append("ArrayList Total Passes   : " + repo.getPasses().size() + "\n");
            consoleArea.append("HashSet Unique IDs       : " + repo.getIssuedPassIds() + "\n");
            consoleArea.append("LinkedHashSet Active Rts : " + repo.getActiveRoutes() + "\n");
            consoleArea.append("TreeSet Sorted Names     : " + repo.getSortedPassengers() + "\n");
            consoleArea.append("LinkedList Recent Count  : " + repo.getRecentQueue().size() + "\n");
        }
    }

    private void runMultithreadDemo() {
        PassPrintQueue queue = new PassPrintQueue(3);
        Thread printer = new Thread(new PassCounterThread.CardPrinterWorker(queue), "CardPrinter");
        PassCounterThread c1 = new PassCounterThread("Express-Counter-1", Thread.MAX_PRIORITY,
                repo, queue, "Raj Karunadasan", 19, 0, 6, 1);
        PassCounterThread c2 = new PassCounterThread("General-Counter-2", Thread.NORM_PRIORITY,
                repo, queue, "Mukesh Sundar", 20, 1, 6, 2);
        PassCounterThread c3 = new PassCounterThread("Express-Counter-3", Thread.MAX_PRIORITY,
                repo, queue, "Sabarish P", 19, 2, 4, 1);

        printer.start();
        c1.start();
        c2.start();
        c3.start();
        new Thread(() -> {
            try {
                c1.join();
                c2.join();
                c3.join();
                queue.markFinished();
                printer.join();
                EventQueue.invokeLater(() -> {
                    refreshPassList("");
                    consoleArea.append("MULTITHREADING COMPLETE: 3 concurrent counters issued & printed passes.\n");
                });
            } catch (InterruptedException ignored) {}
        }).start();
    }

    // 2. ItemListener
    @Override
    public void itemStateChanged(ItemEvent e) {
        updateFarePreview();
        statusBar.setText("ItemListener triggered: Fare preview recalculated.");
    }

    // 3. TextListener
    @Override
    public void textValueChanged(TextEvent e) {
        if (e.getSource() == nameField) {
            charCountLbl.setText("Name length: " + nameField.getText().trim().length() + " chars");
        } else if (e.getSource() == monthsField) {
            updateFarePreview();
        }
    }

    // 4. FocusListener
    @Override
    public void focusGained(FocusEvent e) {
        Component c = e.getComponent();
        c.setBackground(new Color(230, 244, 255));
        statusBar.setText("FocusListener: Editing input field.");
    }

    @Override
    public void focusLost(FocusEvent e) {
        e.getComponent().setBackground(Color.WHITE);
    }

    // 5. KeyListener
    @Override
    public void keyTyped(KeyEvent e) {
        if (e.getSource() == ageField || e.getSource() == monthsField) {
            char ch = e.getKeyChar();
            if (!Character.isDigit(ch) && ch != KeyEvent.VK_BACK_SPACE) {
                e.consume();
                statusBar.setText("KeyListener: Numeric digits only!");
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getSource() == searchField) {
            refreshPassList(searchField.getText());
            statusBar.setText("KeyListener live search: " + passList.getItemCount() + " match(es).");
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {}

    // 6. MouseListener
    @Override
    public void mouseEntered(MouseEvent e) {
        if (e.getSource() instanceof Button) {
            statusBar.setText("MouseListener Hover -> " + ((Button) e.getSource()).getLabel());
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getSource() == passList && passList.getSelectedItem() != null) {
            consoleArea.append("SELECTED -> " + passList.getSelectedItem() + "\n");
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}
}
