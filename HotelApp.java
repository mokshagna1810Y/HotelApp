

import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.control.Alert.AlertType;

import java.util.ArrayList;

public class HotelApp extends Application {

    // ── Colour palette ─────────────────────────────────────────
    private static final String BG         = "#F4F7FF";
    private static final String SURFACE    = "#FFFFFF";
    private static final String BORDER     = "#D6E4F7";
    private static final String BLUE_DARK  = "#1565C0";
    private static final String BLUE_MID   = "#1E88E5";
    private static final String BLUE_LIGHT = "#E3F0FF";
    private static final String TEXT_MAIN  = "#1A1A2E";
    private static final String TEXT_SUB   = "#5C6B8A";
    private static final String GREEN      = "#2E7D32";
    private static final String GREEN_BG   = "#E8F5E9";
    private static final String RED        = "#C62828";
    private static final String RED_BG     = "#FFEBEE";
    private static final String GOLD       = "#E65100";
    private static final String GOLD_BG    = "#FFF3E0";

    private HotelManager manager = new HotelManager();

    private ObservableList<RoomRow>     roomData     = FXCollections.observableArrayList();
    private ObservableList<CustomerRow> customerData = FXCollections.observableArrayList();
    private Label statusBar = new Label();

    private Label lTotal, lAvail, lOccupied, lGuests;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Grand Vista — Hotel Management System");

        BorderPane root = new BorderPane();
        root.setTop(buildHeader());
        root.setCenter(buildTabPane());
        root.setBottom(buildStatusBar());
        root.setStyle("-fx-background-color:" + BG + ";");

        Scene scene = new Scene(root, 1000, 720);
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(640);
        stage.show();

        refreshRoomData();
        refreshCustomerData();
        setStatus("Welcome to Grand Vista Hotel Management System");
    }

    // ══════════════════════════════════════════════════════════
    //  HEADER
    // ══════════════════════════════════════════════════════════
    private HBox buildHeader() {
        Label logo = new Label("Grand Vista");
        logo.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:" + BLUE_DARK + ";"
                    + "-fx-font-family:'Georgia';");
        Label tagline = new Label("Hotel Management System");
        tagline.setStyle("-fx-font-size:11px; -fx-text-fill:" + TEXT_SUB + ";");
        VBox logoBox = new VBox(2, logo, tagline);
        logoBox.setAlignment(Pos.CENTER_LEFT);

        Region vDiv = new Region();
        vDiv.setStyle("-fx-background-color:" + BORDER + ";");
        vDiv.setPrefSize(1, 40);

        lTotal    = badge(String.valueOf(manager.totalRooms())    + "  Total Rooms",  BLUE_DARK, BLUE_LIGHT);
        lAvail    = badge(String.valueOf(manager.availableRooms())+ "  Available",    GREEN,     GREEN_BG);
        lOccupied = badge(String.valueOf(manager.occupiedRooms()) + "  Occupied",     RED,       RED_BG);
        lGuests   = badge(String.valueOf(manager.getAllCustomers().size()) + "  Guests", GOLD,   GOLD_BG);

        HBox stats = new HBox(10, lTotal, lAvail, lOccupied, lGuests);
        stats.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(20, logoBox, vDiv, spacer, stats);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(14, 24, 14, 24));
        header.setStyle("-fx-background-color:" + SURFACE + ";"
                      + "-fx-border-color:" + BORDER + "; -fx-border-width:0 0 1 0;");
        return header;
    }

    private Label badge(String text, String fg, String bg) {
        Label l = new Label(text);
        l.setStyle("-fx-background-color:" + bg + "; -fx-text-fill:" + fg + ";"
                 + "-fx-font-size:12px; -fx-font-weight:bold;"
                 + "-fx-padding:6 14; -fx-background-radius:20;");
        return l;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB PANE
    // ══════════════════════════════════════════════════════════
    private TabPane buildTabPane() {
        TabPane tp = new TabPane();
        tp.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tp.getTabs().addAll(
            buildDashboardTab(),
            buildRoomTab(),
            buildBookingTab(),
            buildCheckoutTab(),
            buildCustomerTab()
        );
        return tp;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB 1 — DASHBOARD
    // ══════════════════════════════════════════════════════════
    private Tab buildDashboardTab() {
        Tab tab = new Tab("  Dashboard  ");

        VBox cTotal    = dashCard("Total Rooms",   String.valueOf(manager.totalRooms()),    BLUE_DARK, BLUE_LIGHT);
        VBox cAvail    = dashCard("Available",      String.valueOf(manager.availableRooms()), GREEN,    GREEN_BG);
        VBox cOccupied = dashCard("Occupied",       String.valueOf(manager.occupiedRooms()),  RED,      RED_BG);
        VBox cGuests   = dashCard("Current Guests", String.valueOf(manager.getAllCustomers().size()), GOLD, GOLD_BG);

        HBox cards = new HBox(14, cTotal, cAvail, cOccupied, cGuests);
        HBox.setHgrow(cTotal,    Priority.ALWAYS);
        HBox.setHgrow(cAvail,    Priority.ALWAYS);
        HBox.setHgrow(cOccupied, Priority.ALWAYS);
        HBox.setHgrow(cGuests,   Priority.ALWAYS);

        TableView<RoomRow> table = buildRoomTable();
        table.setItems(roomData);
        VBox.setVgrow(table, Priority.ALWAYS);

        Button refresh = primaryBtn("Refresh Dashboard");
        refresh.setOnAction(e -> {
            refreshRoomData();
            refreshCustomerData();
            updateDashCard(cTotal,    String.valueOf(manager.totalRooms()));
            updateDashCard(cAvail,    String.valueOf(manager.availableRooms()));
            updateDashCard(cOccupied, String.valueOf(manager.occupiedRooms()));
            updateDashCard(cGuests,   String.valueOf(manager.getAllCustomers().size()));
            refreshHeader();
            setStatus("Dashboard refreshed.");
        });
        HBox btnR = new HBox(refresh);
        btnR.setAlignment(Pos.CENTER_RIGHT);

        VBox content = new VBox(16, cards, sectionLabel("Room Overview"), table, btnR);
        content.setPadding(new Insets(20, 24, 20, 24));
        content.setStyle("-fx-background-color:" + BG + ";");
        VBox.setVgrow(table, Priority.ALWAYS);

        tab.setContent(content);
        return tab;
    }

    private VBox dashCard(String title, String value, String color, String bg) {
        Label lVal = new Label(value);
        lVal.setStyle("-fx-font-size:34px; -fx-font-weight:bold; -fx-text-fill:" + color + ";"
                    + "-fx-font-family:'Georgia';");
        Label lTitle = new Label(title);
        lTitle.setStyle("-fx-font-size:11px; -fx-text-fill:" + TEXT_SUB + "; -fx-font-weight:bold;");

        VBox card = new VBox(4, lVal, lTitle);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18, 22, 18, 22));
        card.setStyle("-fx-background-color:" + SURFACE + "; -fx-background-radius:10;"
                    + "-fx-border-color:" + BORDER + "; -fx-border-radius:10; -fx-border-width:1;");
        return card;
    }

    private void updateDashCard(VBox card, String val) {
        if (!card.getChildren().isEmpty())
            ((Label) card.getChildren().get(0)).setText(val);
    }

    // ══════════════════════════════════════════════════════════
    //  TAB 2 — ROOM MANAGEMENT
    // ══════════════════════════════════════════════════════════
    private Tab buildRoomTab() {
        Tab tab = new Tab("  Rooms  ");

        TextField tfNum   = field("e.g. 501");
        ComboBox<String> cbType = combo("Single","Double","Deluxe","Suite");
        TextField tfPrice = field("e.g. 2500");

        Button addBtn = primaryBtn("Add Room");
        addBtn.setOnAction(e -> {
            try {
                int num    = Integer.parseInt(tfNum.getText().trim());
                String tp  = cbType.getValue();
                double pr  = Double.parseDouble(tfPrice.getText().trim());
                if (tp == null) { alert(AlertType.WARNING, "Please select a room type."); return; }
                if (pr <= 0)    { alert(AlertType.WARNING, "Price must be positive."); return; }
                if (manager.addRoom(num, tp, pr)) {
                    refreshRoomData(); refreshHeader();
                    setStatus("Room " + num + " added.");
                    tfNum.clear(); tfPrice.clear(); cbType.setValue(null);
                } else {
                    alert(AlertType.ERROR, "Room " + num + " already exists.");
                }
            } catch (NumberFormatException ex) {
                alert(AlertType.ERROR, "Enter valid numbers for Room Number and Price.");
            }
        });

        VBox formCard = card("Add New Room",
            formRow("Room Number",     tfNum),
            formRow("Room Type",       cbType),
            formRow("Price / Day (₹)", tfPrice),
            btnRow(addBtn)
        );
        formCard.setMaxWidth(400);

        // Toolbar
        Button sortNum   = outlineBtn("Sort by No.");
        Button sortPrice = outlineBtn("Sort by Price");
        ComboBox<String> filter = combo("All","Available","Occupied");
        filter.setValue("All");
        filter.setMaxWidth(130);

        sortNum.setOnAction(e   -> roomData.setAll(toRoomRows(manager.getRoomsSortedByNumber())));
        sortPrice.setOnAction(e -> roomData.setAll(toRoomRows(manager.getRoomsSortedByPrice())));
        filter.setOnAction(e -> {
            String sel = filter.getValue();
            ArrayList<Room> src = manager.getAllRooms();
            if ("Available".equals(sel)) src = manager.getAvailableRooms();
            else if ("Occupied".equals(sel)) {
                ArrayList<Room> occ = new ArrayList<>();
                for (Room r : manager.getAllRooms()) if (!r.isAvailable()) occ.add(r);
                src = occ;
            }
            roomData.setAll(toRoomRows(src));
        });

        HBox toolbar = new HBox(8, sortNum, sortPrice, hSpacer(), subLabel("Filter:"), filter);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        TableView<RoomRow> table = buildRoomTable();
        table.setItems(roomData);
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox right = new VBox(12, sectionLabel("All Rooms"), toolbar, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox layout = new HBox(20, formCard, right);
        layout.setPadding(new Insets(20, 24, 20, 24));
        layout.setStyle("-fx-background-color:" + BG + ";");

        tab.setContent(layout);
        return tab;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB 3 — BOOKING
    // ══════════════════════════════════════════════════════════
    private Tab buildBookingTab() {
        Tab tab = new Tab("  Book Room  ");

        TextField tfGuest   = field("Full name");
        TextField tfContact = field("Phone number");
        TextField tfDays    = field("Number of days");

        ComboBox<String> cbRoom = new ComboBox<>();
        cbRoom.setPromptText("Select a room");
        cbRoom.setStyle(comboStyle());
        cbRoom.setMaxWidth(Double.MAX_VALUE);

        Button refreshRooms = outlineBtn("Refresh");
        refreshRooms.setOnAction(e -> populateAvailableCombo(cbRoom));
        populateAvailableCombo(cbRoom);

        HBox roomRow = new HBox(8, cbRoom, refreshRooms);
        HBox.setHgrow(cbRoom, Priority.ALWAYS);
        roomRow.setAlignment(Pos.CENTER_LEFT);

        TextArea result = resultArea(GREEN);

        Button bookBtn = primaryBtn("Confirm Booking");
        bookBtn.setOnAction(e -> {
            String sel = cbRoom.getValue();
            if (sel == null) { alert(AlertType.WARNING, "Please select a room."); return; }
            int roomNo;
            try {
                String part = sel.split("\\|")[0].trim();
                roomNo = Integer.parseInt(part.replace("Room", "").trim());
            } catch (Exception ex) { alert(AlertType.ERROR, "Invalid room selection."); return; }

            int days;
            try { days = Integer.parseInt(tfDays.getText().trim()); }
            catch (NumberFormatException ex) { alert(AlertType.ERROR, "Enter a valid number of days."); return; }

            String msg = manager.bookRoom(roomNo, tfGuest.getText().trim(), tfContact.getText().trim(), days);
            result.setText(msg);
            refreshRoomData(); refreshCustomerData(); refreshHeader();
            populateAvailableCombo(cbRoom);
            setStatus("Booking processed for Room " + roomNo);
            tfGuest.clear(); tfContact.clear(); tfDays.clear(); cbRoom.setValue(null);
        });

        VBox formCard = card("New Booking",
            formRow("Guest Name",     tfGuest),
            formRow("Contact No.",    tfContact),
            formRow("Room",           roomRow),
            formRow("Days of Stay",   tfDays),
            btnRow(bookBtn)
        );
        formCard.setMaxWidth(460);

        VBox resultCard = card("Booking Confirmation", result);
        VBox.setVgrow(result, Priority.ALWAYS);
        VBox.setVgrow(resultCard, Priority.ALWAYS);
        HBox.setHgrow(resultCard, Priority.ALWAYS);

        HBox layout = new HBox(20, formCard, resultCard);
        layout.setPadding(new Insets(20, 24, 20, 24));
        layout.setStyle("-fx-background-color:" + BG + ";");

        tab.setContent(layout);
        return tab;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB 4 — CHECKOUT  (FIXED — click row in table to select)
    // ══════════════════════════════════════════════════════════
    private Tab buildCheckoutTab() {
        Tab tab = new Tab("  Checkout  ");

        // Build a separate occupied-rooms table
        TableView<RoomRow> occupiedTable = buildRoomTable();
        ObservableList<RoomRow> occupiedData = FXCollections.observableArrayList();
        occupiedTable.setItems(occupiedData);
        occupiedTable.setPlaceholder(new Label("No rooms currently occupied."));
        VBox.setVgrow(occupiedTable, Priority.ALWAYS);

        // Helper to reload occupied list
        Runnable reloadOccupied = () -> {
            occupiedData.clear();
            for (Room r : manager.getAllRooms())
                if (!r.isAvailable()) occupiedData.add(new RoomRow(r));
        };
        reloadOccupied.run();

        TextArea result = resultArea(RED);

        // Instruction label
        Label hint = subLabel("Click a row in the table to select the room, then press Checkout.");

        Button refreshBtn = outlineBtn("Refresh List");
        refreshBtn.setOnAction(e -> { reloadOccupied.run(); setStatus("List refreshed."); });

        Button checkoutBtn = new Button("Checkout Selected Room");
        checkoutBtn.setStyle("-fx-background-color:" + RED + "; -fx-text-fill:white;"
                           + "-fx-font-size:12px; -fx-font-weight:bold; -fx-padding:8 20;"
                           + "-fx-background-radius:7; -fx-cursor:hand;");
        checkoutBtn.setOnAction(e -> {
            RoomRow selected = occupiedTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                alert(AlertType.WARNING, "Please click on a room row in the table first.");
                return;
            }
            int roomNo = selected.getRoomNumber();
            String msg = manager.checkoutRoom(roomNo);
            result.setText(msg);
            reloadOccupied.run();
            refreshRoomData(); refreshCustomerData(); refreshHeader();
            setStatus("Checkout complete — Room " + roomNo + " is now available.");
        });

        HBox toolbar = new HBox(10, hint, hSpacer(), refreshBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        HBox btnR = new HBox(checkoutBtn);
        btnR.setAlignment(Pos.CENTER_RIGHT);

        VBox leftCard = card("Occupied Rooms", toolbar, occupiedTable, btnR);
        VBox.setVgrow(occupiedTable, Priority.ALWAYS);
        VBox.setVgrow(leftCard, Priority.ALWAYS);
        HBox.setHgrow(leftCard, Priority.ALWAYS);

        VBox resultCard = card("Checkout Summary", result);
        VBox.setVgrow(result, Priority.ALWAYS);
        VBox.setVgrow(resultCard, Priority.ALWAYS);
        resultCard.setMaxWidth(320);
        resultCard.setMinWidth(260);

        HBox layout = new HBox(20, leftCard, resultCard);
        layout.setPadding(new Insets(20, 24, 20, 24));
        layout.setStyle("-fx-background-color:" + BG + ";");

        tab.setContent(layout);
        return tab;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB 5 — CUSTOMERS
    // ══════════════════════════════════════════════════════════
    private Tab buildCustomerTab() {
        Tab tab = new Tab("  Guests  ");

        TableView<CustomerRow> table = new TableView<>();
        table.setStyle(tableStyle());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No guests currently checked in."));
        table.setItems(customerData);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<CustomerRow,Integer> colId   = tableCol("Cust. ID",      "customerId",  90);
        TableColumn<CustomerRow,String>  colName = tableCol("Name",           "name",       170);
        TableColumn<CustomerRow,String>  colCont = tableCol("Contact",        "contact",    130);
        TableColumn<CustomerRow,Integer> colRoom = tableCol("Room",           "roomNumber",  80);
        TableColumn<CustomerRow,Integer> colDays = tableCol("Days",           "daysStayed",  70);
        TableColumn<CustomerRow,Double>  colBill = tableCol("Total Bill (₹)", "totalBill",  130);
        table.getColumns().addAll(colId, colName, colCont, colRoom, colDays, colBill);

        Button refresh = outlineBtn("Refresh");
        refresh.setOnAction(e -> { refreshCustomerData(); setStatus("Guest list refreshed."); });
        HBox btnR = new HBox(refresh);
        btnR.setAlignment(Pos.CENTER_RIGHT);

        VBox content = new VBox(12, sectionLabel("Current Guests"), btnR, table);
        content.setPadding(new Insets(20, 24, 20, 24));
        content.setStyle("-fx-background-color:" + BG + ";");
        VBox.setVgrow(table, Priority.ALWAYS);

        tab.setContent(content);
        return tab;
    }

    // ══════════════════════════════════════════════════════════
    //  STATUS BAR
    // ══════════════════════════════════════════════════════════
    private HBox buildStatusBar() {
        statusBar.setStyle("-fx-font-size:11px; -fx-text-fill:" + TEXT_SUB + ";");
        HBox bar = new HBox(statusBar);
        bar.setPadding(new Insets(6, 16, 6, 16));
        bar.setStyle("-fx-background-color:" + SURFACE + "; -fx-border-color:" + BORDER + ";"
                   + "-fx-border-width:1 0 0 0;");
        return bar;
    }

    // ══════════════════════════════════════════════════════════
    //  ROOM TABLE
    // ══════════════════════════════════════════════════════════
    private TableView<RoomRow> buildRoomTable() {
        TableView<RoomRow> table = new TableView<>();
        table.setStyle(tableStyle());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No rooms to display."));

        TableColumn<RoomRow,Integer> colNum   = tableCol("Room No",      "roomNumber",   80);
        TableColumn<RoomRow,String>  colType  = tableCol("Type",         "roomType",    100);
        TableColumn<RoomRow,Double>  colPrice = tableCol("Price/Day (₹)","pricePerDay", 120);
        TableColumn<RoomRow,String>  colStat  = tableCol("Status",       "status",       95);
        TableColumn<RoomRow,String>  colGuest = tableCol("Guest",        "guestName",   160);

        colStat.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                if ("Available".equals(item))
                    setStyle("-fx-text-fill:" + GREEN + "; -fx-font-weight:bold;"
                           + "-fx-background-color:" + GREEN_BG + ";");
                else
                    setStyle("-fx-text-fill:" + RED + "; -fx-font-weight:bold;"
                           + "-fx-background-color:" + RED_BG + ";");
            }
        });

        table.getColumns().addAll(colNum, colType, colPrice, colStat, colGuest);
        return table;
    }

    // ══════════════════════════════════════════════════════════
    //  DATA HELPERS
    // ══════════════════════════════════════════════════════════
    private void refreshRoomData()     { roomData.setAll(toRoomRows(manager.getAllRooms())); }

    private void refreshCustomerData() {
        customerData.clear();
        for (Customer c : manager.getAllCustomers()) {
            Room r = manager.findRoom(c.getRoomNumber());
            double price = (r != null) ? r.getPricePerDay() : 0;
            customerData.add(new CustomerRow(c.getCustomerId(), c.getName(), c.getContact(),
                c.getRoomNumber(), c.getDaysStayed(), price * c.getDaysStayed()));
        }
    }

    private ArrayList<RoomRow> toRoomRows(ArrayList<Room> rooms) {
        ArrayList<RoomRow> rows = new ArrayList<>();
        for (Room r : rooms) rows.add(new RoomRow(r));
        return rows;
    }

    private void populateAvailableCombo(ComboBox<String> cb) {
        cb.getItems().clear();
        for (Room r : manager.getAvailableRooms())
            cb.getItems().add("Room " + r.getRoomNumber() + " | " + r.getRoomType() + " | ₹" + r.getPricePerDay() + "/day");
    }

    private void refreshHeader() {
        lTotal.setText(manager.totalRooms() + "  Total Rooms");
        lAvail.setText(manager.availableRooms() + "  Available");
        lOccupied.setText(manager.occupiedRooms() + "  Occupied");
        lGuests.setText(manager.getAllCustomers().size() + "  Guests");
    }

    // ══════════════════════════════════════════════════════════
    //  UI HELPERS
    // ══════════════════════════════════════════════════════════
    private VBox card(String title, javafx.scene.Node... children) {
        Label hdr = new Label(title);
        hdr.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:" + TEXT_MAIN + ";");
        Region line = new Region();
        line.setPrefHeight(1); line.setMaxWidth(Double.MAX_VALUE);
        line.setStyle("-fx-background-color:" + BORDER + ";");

        VBox box = new VBox(10, hdr, line);
        for (javafx.scene.Node n : children) box.getChildren().add(n);
        box.setPadding(new Insets(16));
        box.setStyle("-fx-background-color:" + SURFACE + "; -fx-background-radius:10;"
                   + "-fx-border-color:" + BORDER + "; -fx-border-radius:10; -fx-border-width:1;");
        return box;
    }

    private HBox formRow(String label, javafx.scene.Node input) {
        Label l = new Label(label);
        l.setStyle("-fx-font-size:12px; -fx-text-fill:" + TEXT_SUB + "; -fx-font-weight:bold;");
        l.setMinWidth(130);
        if (input instanceof Region) ((Region) input).setMaxWidth(Double.MAX_VALUE);
        HBox row = new HBox(12, l, input);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(input, Priority.ALWAYS);
        return row;
    }

    private HBox btnRow(Button btn) {
        HBox r = new HBox(btn);
        r.setAlignment(Pos.CENTER_RIGHT);
        r.setPadding(new Insets(4, 0, 0, 0));
        return r;
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:" + TEXT_MAIN + ";");
        return l;
    }

    private Label subLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:11px; -fx-text-fill:" + TEXT_SUB + ";");
        return l;
    }

    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color:" + BG + "; -fx-text-fill:" + TEXT_MAIN + ";"
                  + "-fx-prompt-text-fill:#AABBDD;"
                  + "-fx-border-color:" + BORDER + "; -fx-border-radius:6;"
                  + "-fx-background-radius:6; -fx-padding:7 10; -fx-font-size:12px;");
        return tf;
    }

    private String comboStyle() {
        return "-fx-background-color:" + BG + "; -fx-border-color:" + BORDER + ";"
             + "-fx-border-radius:6; -fx-background-radius:6; -fx-font-size:12px;";
    }

    private ComboBox<String> combo(String... items) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll(items);
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setStyle(comboStyle());
        return cb;
    }

    private Button primaryBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:" + BLUE_DARK + "; -fx-text-fill:white;"
                 + "-fx-font-size:12px; -fx-font-weight:bold; -fx-padding:8 20;"
                 + "-fx-background-radius:7; -fx-cursor:hand;");
        b.setOnMouseEntered(e -> b.setStyle(b.getStyle().replace(BLUE_DARK, BLUE_MID)));
        b.setOnMouseExited(e  -> b.setStyle(b.getStyle().replace(BLUE_MID,  BLUE_DARK)));
        return b;
    }

    private Button outlineBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:transparent; -fx-text-fill:" + BLUE_DARK + ";"
                 + "-fx-font-size:12px; -fx-border-color:" + BLUE_DARK + ";"
                 + "-fx-border-radius:7; -fx-background-radius:7;"
                 + "-fx-padding:7 14; -fx-cursor:hand;");
        b.setOnMouseEntered(e -> b.setStyle(b.getStyle().replace("transparent", BLUE_LIGHT)));
        b.setOnMouseExited(e  -> b.setStyle(b.getStyle().replace(BLUE_LIGHT, "transparent")));
        return b;
    }

    private TextArea resultArea(String accentColor) {
        TextArea ta = new TextArea();
        ta.setEditable(false);
        ta.setWrapText(true);
        ta.setStyle("-fx-control-inner-background:" + BG + "; -fx-text-fill:" + accentColor + ";"
                  + "-fx-font-family:'Courier New'; -fx-font-size:12px;"
                  + "-fx-border-color:" + BORDER + "; -fx-border-radius:6;");
        VBox.setVgrow(ta, Priority.ALWAYS);
        return ta;
    }

    private String tableStyle() {
        return "-fx-background-color:" + SURFACE + "; -fx-control-inner-background:" + SURFACE + ";"
             + "-fx-border-color:" + BORDER + "; -fx-border-radius:8; -fx-background-radius:8;";
    }

    private <S,T> TableColumn<S,T> tableCol(String title, String prop, double w) {
        TableColumn<S,T> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(prop));
        col.setPrefWidth(w);
        return col;
    }

    private Region hSpacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private void setStatus(String msg) { statusBar.setText("●  " + msg); }

    private void alert(AlertType type, String msg) {
        Alert a = new Alert(type, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.setTitle(type == AlertType.ERROR ? "Error" : "Notice");
        a.showAndWait();
    }

    // ══════════════════════════════════════════════════════════
    //  ROW MODELS
    // ══════════════════════════════════════════════════════════
    public static class RoomRow {
        private final SimpleIntegerProperty roomNumber;
        private final SimpleStringProperty  roomType;
        private final SimpleDoubleProperty  pricePerDay;
        private final SimpleStringProperty  status;
        private final SimpleStringProperty  guestName;

        public RoomRow(Room r) {
            roomNumber  = new SimpleIntegerProperty(r.getRoomNumber());
            roomType    = new SimpleStringProperty(r.getRoomType());
            pricePerDay = new SimpleDoubleProperty(r.getPricePerDay());
            status      = new SimpleStringProperty(r.getStatus());
            guestName   = new SimpleStringProperty(r.getGuestName().isEmpty() ? "—" : r.getGuestName());
        }

        public int    getRoomNumber()  { return roomNumber.get(); }
        public String getRoomType()    { return roomType.get(); }
        public double getPricePerDay() { return pricePerDay.get(); }
        public String getStatus()      { return status.get(); }
        public String getGuestName()   { return guestName.get(); }
    }

    public static class CustomerRow {
        private final SimpleIntegerProperty customerId;
        private final SimpleStringProperty  name;
        private final SimpleStringProperty  contact;
        private final SimpleIntegerProperty roomNumber;
        private final SimpleIntegerProperty daysStayed;
        private final SimpleDoubleProperty  totalBill;

        public CustomerRow(int id, String name, String contact, int room, int days, double bill) {
            customerId  = new SimpleIntegerProperty(id);
            this.name   = new SimpleStringProperty(name);
            this.contact= new SimpleStringProperty(contact);
            roomNumber  = new SimpleIntegerProperty(room);
            daysStayed  = new SimpleIntegerProperty(days);
            totalBill   = new SimpleDoubleProperty(Math.round(bill * 100.0) / 100.0);
        }

        public int    getCustomerId()  { return customerId.get(); }
        public String getName()        { return name.get(); }
        public String getContact()     { return contact.get(); }
        public int    getRoomNumber()  { return roomNumber.get(); }
        public int    getDaysStayed()  { return daysStayed.get(); }
        public double getTotalBill()   { return totalBill.get(); }
    }

    public static void main(String[] args) { launch(args); }
}