package com.example.finalproject2;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;

public class finalproject2 extends Application {

    Stage stg;
    box bx;
    savepast sp;
    foodlist fl;


    @Override
    public void start(Stage p) {
        stg = p;
        bx = new box();
        sp = new savepast();
        fl = new foodlist();
        stg.setTitle("Restaurant Ordering System");
        pg1();
        stg.show();
    }

    private HBox topbar() {
        HBox h = new HBox(10);
        h.setPadding(new Insets(10));
        h.setStyle("-fx-background-color: darkslategray;");

        Button b1 = new Button("Home");
        Button b2 = new Button("Menu");
        Button b3 = new Button("Cart (" + bx.cnt() + ")");
        Button b4 = new Button("Order History");
        Button b5 = new Button("Exit");

        String st = "-fx-background-color: royalblue; -fx-text-fill: white; -fx-font-size: 12px;";
        b1.setStyle(st);
        b2.setStyle(st);
        b3.setStyle(st);
        b4.setStyle(st);
        b5.setStyle("-fx-background-color: firebrick; -fx-text-fill: white;");

        b1.setOnAction(e -> pg1());
        b2.setOnAction(e -> pg2());
        b3.setOnAction(e -> pg3());
        b4.setOnAction(e -> pg4());
        b5.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.CONFIRMATION);
            a.setTitle("Exit");
            a.setHeaderText("Are you sure?");
            a.showAndWait().ifPresent(r -> {
                if (r == ButtonType.OK) stg.close();
            });
        });

        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);

        h.getChildren().addAll(b1, b2, b3, b4, r, b5);
        return h;
    }

    private void pg1() {
        BorderPane bp = new BorderPane();
        bp.setTop(topbar());

        VBox v = new VBox(20);
        v.setAlignment(Pos.CENTER);
        v.setPadding(new Insets(50));

        Label l1 = new Label("Welcome to Our Restaurant!");
        l1.setFont(Font.font("Arial", FontWeight.BOLD, 36));

        Label l2 = new Label("Delicious food at your fingertips");
        l2.setFont(Font.font("Arial", 18));

        Button b = new Button("Order Now");
        b.setStyle("-fx-background-color: seagreen; -fx-text-fill: white; -fx-font-size: 18;");
        b.setOnAction(e -> pg2());

        v.getChildren().addAll(l1, l2, b);
        bp.setCenter(v);

        Scene sc = new Scene(bp, 800, 600);
        stg.setScene(sc);
    }

    private void pg2() {
        BorderPane bp = new BorderPane();
        bp.setTop(topbar());

        VBox v = new VBox(15);
        v.setPadding(new Insets(20));

        Label l = new Label("Our Menu");
        l.setFont(Font.font("Arial", FontWeight.BOLD, 28));

        ScrollPane spn = new ScrollPane();
        VBox vb = new VBox(10);
        vb.setPadding(new Insets(10));

        for (fooditem it : fl.getall()) {
            vb.getChildren().add(menuBox(it));
        }

        spn.setContent(vb);
        spn.setFitToWidth(true);

        v.getChildren().addAll(l, spn);
        bp.setCenter(v);

        Scene sc = new Scene(bp, 800, 600);
        stg.setScene(sc);
    }

    private HBox menuBox(fooditem it) {
        HBox h = new HBox(15);
        h.setPadding(new Insets(10));
        h.setStyle("-fx-border-color: gray; -fx-background-color: whitesmoke;");
        h.setAlignment(Pos.CENTER_LEFT);
        VBox v = new VBox(5);
        Label n = new Label(it.getN());
        n.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        Label p = new Label("$" + String.format("%.2f", it.getP()));
        v.getChildren().addAll(n, p);

        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);

        Button b = new Button("Add to Cart");
        b.setStyle("-fx-background-color: forestgreen; -fx-text-fill:white;");
        b.setOnAction(e -> {
            bx.put(it);
            alert("Added", it.getN() + " added to cart!");
            pg2();
        });

        h.getChildren().addAll(v, r, b);
        return h;
    }

    private void pg3() {
        BorderPane bp = new BorderPane();
        bp.setTop(topbar());

        VBox v = new VBox(15);
        v.setPadding(new Insets(20));

        Label t = new Label("Your Cart");
        t.setFont(Font.font("Arial", FontWeight.BOLD, 28));

        if (bx.giv().isEmpty()) {
            Label emp = new Label("Your cart is empty!");
            v.getChildren().addAll(t, emp);
        } else {
            ScrollPane spn = new ScrollPane();
            VBox vb = new VBox(10);
            vb.setPadding(new Insets(10));

            for (fooditem it : bx.giv()) vb.getChildren().add(cartBox(it));

            spn.setContent(vb);
            spn.setFitToWidth(true);

            Label tot = new Label("Total: $" + String.format("%.2f", bx.tot()));
            tot.setFont(Font.font("Arial", FontWeight.BOLD, 20));

            HBox hb = new HBox(10);
            hb.setAlignment(Pos.CENTER);

            Button clr = new Button("Clear");
            clr.setStyle("-fx-background-color: crimson; -fx-text-fill:white;");
            clr.setOnAction(e -> {
                bx.clr();
                pg3();
            });

            Button plc = new Button("Place Order");
            plc.setStyle("-fx-background-color: seagreen; -fx-text-fill:white;");
            plc.setOnAction(e -> makeorder());

            hb.getChildren().addAll(clr, plc);

            v.getChildren().addAll(t, spn, tot, hb);
        }

        bp.setCenter(v);
        Scene sc = new Scene(bp, 800, 600);
        stg.setScene(sc);
    }

    private HBox cartBox(fooditem it) {
        HBox h = new HBox(15);
        h.setPadding(new Insets(10));
        h.setStyle("-fx-border-color: gray; -fx-background-color: whitesmoke;");
        h.setAlignment(Pos.CENTER_LEFT);

        Label n = new Label(it.getN());
        n.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        n.setPrefWidth(200);

        Label p = new Label("$" + String.format("%.2f", it.getP()));

        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);

        Button rm = new Button("Remove");
        rm.setStyle("-fx-background-color: firebrick; -fx-text-fill:white;");
        rm.setOnAction(e -> {
            bx.del(it);
            pg3();
        });

        h.getChildren().addAll(n, p, r, rm);
        return h;
    }

    private void makeorder() {
        odr o = new odr(new ArrayList<>(bx.giv()), bx.tot());
        sp.add(o);
        bx.clr();
        alert("Order Placed", "Order ID: " + o.getid());
        pg4();
    }

    private void pg4() {
        BorderPane bp = new BorderPane();
        bp.setTop(topbar());

        VBox v = new VBox(15);
        v.setPadding(new Insets(20));

        Label t = new Label("Order History");
        t.setFont(Font.font("Arial", FontWeight.BOLD, 28));

        if (sp.getall().isEmpty()) {
            Label emp = new Label("No orders yet!");
            v.getChildren().addAll(t, emp);
        } else {
            ScrollPane spn = new ScrollPane();
            VBox vb = new VBox(15);
            vb.setPadding(new Insets(10));

            for (odr o : sp.getall()) vb.getChildren().add(orderbox(o));

            spn.setContent(vb);
            spn.setFitToWidth(true);

            v.getChildren().addAll(t, spn);
        }

        bp.setCenter(v);
        Scene sc = new Scene(bp, 800, 600);
        stg.setScene(sc);
    }

    private VBox orderbox(odr o) {
        VBox b = new VBox(10);
        b.setPadding(new Insets(15));
        b.setStyle("-fx-border-color: dimgray; -fx-background-color: ghostwhite;");

        Label id = new Label("Order ID: " + o.getid());
        Label dt = new Label("Date: " + o.getdt());
        Label itm = new Label("Items:");
        VBox itms = new VBox(5);

        for (fooditem f : o.getitm()) {
            itms.getChildren().add(new Label(" • " + f.getN() + " - $" + f.getP()));
        }

        Label tot = new Label("Total: $" + o.gettot());

        b.getChildren().addAll(id, dt, itm, itms, tot);
        return b;
    }

    private void alert(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t);
        a.setHeaderText(null);
        a.setContentText(m);
        a.showAndWait();
    }

    public static void main(String[] a) {
        launch(a);
    }
}

class fooditem {
    String n;
    double p;
    public fooditem(String n,double p){this.n=n;this.p=p;}
    public String getN(){return n;}
    public double getP(){return p;}
}

class foodlist {
    List<fooditem> l=new ArrayList<>();
    public foodlist(){
        l.add(new fooditem("Burger",8.99));
        l.add(new fooditem("Pizza",12.99));
        l.add(new fooditem("Pasta",10.99));
        l.add(new fooditem("Salad",6.99));
        l.add(new fooditem("Fries",3.99));
        l.add(new fooditem("Soda",2.49));
        l.add(new fooditem("Ice Cream",4.99));
        l.add(new fooditem("Sandwich",7.99));
    }
    public List<fooditem> getall(){return l;}
}

class box {
    List<fooditem> l=new ArrayList<>();
    public void put(fooditem i){l.add(i);}
    public void del(fooditem i){l.remove(i);}
    public List<fooditem> giv(){return l;}
    public int cnt(){return l.size();}
    public double tot(){double t=0; for(fooditem i:l)t+=i.p; return t;}
    public void clr(){l.clear();}
}

class odr {
    static int k=1000;
    int id;
    List<fooditem> items;
    double tot;
    String d;
    public odr(List<fooditem> it,double t){
        id=k++;
        items=it;
        tot=t;
        d=java.time.LocalDateTime.now().toString();
    }
    public int getid(){return id;}
    public List<fooditem> getitm(){return items;}
    public double gettot(){return tot;}
    public String getdt(){return d;}
}

class savepast {
    List<odr> l=new ArrayList<>();
    public void add(odr o){l.add(o);}
    public List<odr> getall(){return l;}
}
