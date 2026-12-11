package com.foodrescue.javafx;

import com.foodrescue.javafx.examplefeature.ui.FoodRequestsScreen;
import com.foodrescue.javafx.examplefeature.ui.HomeScreen;
import com.foodrescue.javafx.examplefeature.ui.DashboardScreen;
import com.foodrescue.javafx.examplefeature.ui.DonateScreen;
import com.foodrescue.javafx.examplefeature.ui.AvailableFoodScreen;
import com.foodrescue.javafx.examplefeature.ui.RequestFoodScreen;
import com.foodrescue.javafx.examplefeature.ui.AboutScreen;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

public class FoodRescueFX extends Application {

    private static Stage primaryStage;
    private static ConfigurableApplicationContext springContext;

    @Override
    public void init() {

        springContext = SpringApplication.run(
                com.foodrescue.javafx.Application.class,
                "--server.port=8082"
        );
    }

    @Override
    public void start(Stage stage) {

        primaryStage = stage;

        primaryStage.setTitle("Food Rescue");

        Scene scene = new Scene(new HomeScreen());

        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void showPage(String page) {

        if (primaryStage == null) {
            return;
        }

        Parent root;

        switch (page.toLowerCase()) {

            case "home":
                root = new HomeScreen();
                break;

            case "dashboard":
                root = new DashboardScreen();
                break;

            case "donate":
                root = new DonateScreen();
                break;

            case "available":
                root = new AvailableFoodScreen();
                break;

            case "request":
                root = new RequestFoodScreen();
                break;

            case "foodrequests":
                root = new FoodRequestsScreen();
                break;

            case "about":
                root = new AboutScreen();
                break;

            default:
                root = new HomeScreen();
                break;
        }

        primaryStage.getScene().setRoot(root);

        primaryStage.setIconified(false);
        primaryStage.setMaximized(true);
    }

    public static <T> T getBean(Class<T> type) {

        if (springContext == null) {
            throw new IllegalStateException(
                    "Spring application context is not initialized."
            );
        }

        return springContext.getBean(type);
    }

    @Override
    public void stop() {

        if (springContext != null) {
            springContext.close();
        }
    }

    public static void main(String[] args) {

        launch(args);
    }
}