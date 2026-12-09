package com.blockhire.desktop.ui.student;

import com.blockhire.desktop.model.JobApplicationDTO;
import com.blockhire.desktop.model.OfferDTO;
import com.blockhire.desktop.service.ApplicationService;
import com.blockhire.desktop.service.OfferService;
import com.blockhire.desktop.ui.common.UiUtils;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;

public class OfferView {

    private final ApplicationService applicationService = new ApplicationService();
    private final OfferService offerService = new OfferService();
    private final Long studentId;
    private final VBox root = new VBox(16);
    private final VBox offerDetails = new VBox(8);

    public OfferView(Long studentId) {
        this.studentId = studentId;
    }

    public Node build() {
        Label heading = new Label("Offers");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a2340;");

        ComboBox<JobApplicationDTO> applicationBox = new ComboBox<>();
        applicationBox.setPromptText("Select an application to view its offer");
        applicationBox.setMaxWidth(500);
        applicationBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(JobApplicationDTO app) {
                return app == null ? "" : app.getCompanyName() + " — " + app.getJobRole() + " (" + app.getStatus() + ")";
            }

            @Override
            public JobApplicationDTO fromString(String string) {
                return null;
            }
        });

        offerDetails.setPadding(new Insets(16));
        offerDetails.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        offerDetails.getChildren().add(new Label("Select an application above to see offer details."));

        applicationBox.setOnAction(e -> {
            JobApplicationDTO selected = applicationBox.getValue();
            if (selected != null) {
                loadOffer(selected.getId());
            }
        });

        root.getChildren().setAll(heading, applicationBox, offerDetails);

        UiUtils.runAsync(
                () -> applicationService.getByStudent(studentId),
                applications -> javafx.application.Platform.runLater(() -> {
                    applicationBox.getItems().setAll(applications);
                    if (!applications.isEmpty()) {
                        applicationBox.getSelectionModel().selectFirst();
                        loadOffer(applications.get(0).getId());
                    }
                }),
                error -> root.getChildren().add(new Label("Failed to load applications: " + error.getMessage()))
        );

        return root;
    }

    private void loadOffer(Long applicationId) {
        UiUtils.runAsync(
                () -> offerService.getByApplication(applicationId),
                this::renderOffer,
                error -> javafx.application.Platform.runLater(() ->
                        offerDetails.getChildren().setAll(new Label("Failed to load offer: " + error.getMessage())))
        );
    }

    private void renderOffer(List<OfferDTO> offers) {
        javafx.application.Platform.runLater(() -> {
            if (offers.isEmpty()) {
                offerDetails.getChildren().setAll(new Label("No offer has been generated for this application yet."));
                return;
            }
            OfferDTO offer = offers.get(0);
            offerDetails.getChildren().setAll(
                    infoLine("Position", offer.getPosition()),
                    infoLine("Package (LPA)", String.valueOf(offer.getPackageOffered())),
                    infoLine("Offer Date", String.valueOf(offer.getOfferDate())),
                    infoLine("Status", offer.getOfferStatus())
            );
        });
    }

    private Label infoLine(String label, String value) {
        Label l = new Label(label + ": " + value);
        l.setStyle("-fx-font-size: 14px;");
        return l;
    }
}