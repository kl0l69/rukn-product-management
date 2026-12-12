package com.pms.controller;

import javafx.fxml.FXML;
import javafx.scene.CacheHint;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.VBox;

public class AboutController {
    @FXML private ScrollPane aboutScroll;
    @FXML private VBox aboutContent;

    @FXML
    private void initialize() {
        aboutContent.setCache(true);
        aboutContent.setCacheHint(CacheHint.SPEED);
        aboutScroll.addEventFilter(ScrollEvent.SCROLL, event -> {
            double scrollableHeight = aboutContent.getBoundsInLocal().getHeight()
                    - aboutScroll.getViewportBounds().getHeight();
            if (scrollableHeight > 0 && event.getDeltaY() != 0) {
                double nextValue = aboutScroll.getVvalue()
                        - (event.getDeltaY() * 2.5 / scrollableHeight);
                aboutScroll.setVvalue(Math.max(aboutScroll.getVmin(),
                        Math.min(aboutScroll.getVmax(), nextValue)));
                event.consume();
            }
        });
    }
}
