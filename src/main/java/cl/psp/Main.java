package cl.psp;

import com.structurizr.Workspace;
import com.structurizr.model.Component;
import com.structurizr.model.Container;
import com.structurizr.model.Model;
import com.structurizr.model.Person;
import com.structurizr.model.SoftwareSystem;
import com.structurizr.model.Tags;
import com.structurizr.util.WorkspaceUtils;
import com.structurizr.view.*;

import com.structurizr.view.Border;

import java.io.File;

public class Main {

    public static void main(String[] args) throws Exception {

        Workspace workspace = new Workspace(
                "FASOW Architecture",
                "Container- and component-level architecture of the FASOW reflective tower."
        );
        Model model = workspace.getModel();
        ViewSet views = workspace.getViews();

        // --- SYSTEM (system boundary) ---
        SoftwareSystem fasow = model.addSoftwareSystem(
                "FASOW",
                "Reflective Tower Architecture for ABM on Social Network Sites."
        );

        // --- PEOPLE ---
        Person abmUser = model.addPerson(
                "ABM User",
                "Configures and runs simulations."
        );
        Person abmDeveloper = model.addPerson(
                "ABM Developer",
                "Configures and extends the architecture."
        );

        abmUser.uses(fasow, "Configures experiments via FASOW services");
        abmDeveloper.uses(fasow, "Extends and configures levels and outputs");

        // --- CONTAINERS (inside FASOW) ---
        Container baseApi = fasow.addContainer(
                "BaseAPI",
                "User-facing API to configure simulations.",
                "TypeScript"
        );
        Container towerHandler = fasow.addContainer(
                "TowerHandler",
                "Manages levels and modules.",
                "TypeScript"
        );
        Container dataHandler = fasow.addContainer(
                "DataHandler",
                "Collects and formats output data.",
                "TypeScript"
        );

        Container calibrationLevel = fasow.addContainer(
                "Calibration Level",
                "Defines input and creates ABM instances.",
                "TypeScript"
        );
        Container environmentLevel = fasow.addContainer(
                "Environment Level",
                "Defines SNS behavior.",
                "TypeScript"
        );
        Container agentLevel = fasow.addContainer(
                "Agent Level",
                "Defines agent types and states.",
                "TypeScript"
        );
        Container actionLevel = fasow.addContainer(
                "Action Level",
                "Defines actions and transitions.",
                "TypeScript"
        );

        // --- CONTAINER-LEVEL RELATIONSHIPS ---

        // People -> containers
        abmUser.uses(baseApi, "Configures experiments");
        abmDeveloper.uses(towerHandler, "Configures levels and extensions");
        abmDeveloper.uses(dataHandler, "Configures expected simulation outputs");

        // BaseAPI -> Calibration Level
        baseApi.uses(calibrationLevel,
                "Creates ABM instances for WoM marketing on a given SNS");

        // TowerHandler -> Levels
        towerHandler.uses(calibrationLevel, "Access level");
        towerHandler.uses(environmentLevel, "Access level");
        towerHandler.uses(agentLevel, "Access level");
        towerHandler.uses(actionLevel, "Access level");

        // DataHandler -> Levels (if it queries them; keep or remove as you wish)
        dataHandler.uses(calibrationLevel, "Access level");
        dataHandler.uses(environmentLevel, "Access level");
        dataHandler.uses(agentLevel, "Access level");
        dataHandler.uses(actionLevel, "Access level");

        // Bidirectional relationships between tower levels
        calibrationLevel.uses(environmentLevel,
                "");
        environmentLevel.uses(calibrationLevel,
                "");

        environmentLevel.uses(agentLevel,
                "");
        agentLevel.uses(environmentLevel,
                "");

        agentLevel.uses(actionLevel,
                "");
        actionLevel.uses(agentLevel,
                "");

        // --- CONTAINER VIEW (FIGURE 1) ---
        ContainerView containerView = views.createContainerView(
                fasow,
                "fasow-containers",
                "Container view of the FASOW architecture."
        );
        containerView.addAllPeople();
        containerView.addAllContainers();


        // --- STYLES ---
        Styles styles = views.getConfiguration().getStyles();
        styles.addElementStyle(Tags.SOFTWARE_SYSTEM)
                .background("#1168bd").color("#ffffff");
        styles.addElementStyle(Tags.CONTAINER)
                .background("#438dd5").color("#ffffff");
        styles.addElementStyle(Tags.PERSON)
                .background("#08427b").color("#ffffff")
                .shape(Shape.Person);
        styles.addElementStyle("API")
                .background("#2E8B57")   // SeaGreen
                .color("#ffffff")
                .border(Border.Solid)
                .strokeWidth(2);
        styles.addElementStyle("LevelComponent")
                .background("#6A5ACD")
                .color("#ffffff");
        styles.addElementStyle("DeveloperAPI")
                .background("#2E8B57")
                .color("#ffffff");

        baseApi.addTags("API");

        // ---------------------------------------------------------------------
        //  COMPONENT VIEW (FIGURE 2) — internal structure of Calibration Level
        // ---------------------------------------------------------------------

        // Internal components inside Calibration Level
        Component developerExtensionApi = calibrationLevel.addComponent(
                "MetaAPI",
                "Developer-facing API to configure and extend the Calibration Level.",
                "TypeScript module"
        );

        Component calibrationCore = calibrationLevel.addComponent(
                "Level",
                "Defines input parameters and creates ABM instances for WoM marketing.",
                "TypeScript module"
        );

        Component calibrationMetaLevel = calibrationLevel.addComponent(
                "MetaLevel",
                "Implements reflective logic to load and validate extensions.",
                "TypeScript module"
        );

        Component calibrationExtensions = calibrationLevel.addComponent(
                "Extensions",
                "Developer-provided extensions for this level.",
                "TypeScript modules"
        );

        // Tags for styling
        developerExtensionApi.addTags("DeveloperAPI");
        calibrationCore.addTags("LevelComponent");
        calibrationMetaLevel.addTags("LevelComponent");
        calibrationExtensions.addTags("LevelComponent");

        // Component-level relationships (NO container<->component parents!)

        // Developer uses the internal Developer Extension API
        dataHandler.uses(developerExtensionApi,
                "Configures and extends this level");

        towerHandler.uses(developerExtensionApi,
                "Configures and extends this level");

        // BaseAPI interacts with the core calibration logic
        baseApi.uses(calibrationCore,
                "Configures calibration parameters for a specific SNS");

        // Developer API delegates to MetaLevel
        developerExtensionApi.uses(calibrationMetaLevel,
                "Delegates extension and configuration requests");

        developerExtensionApi.uses(dataHandler,"");
        developerExtensionApi.uses(towerHandler,"");

        // MetaLevel configures core and manages extensions
        calibrationMetaLevel.uses(calibrationCore,
                "Configures level core behaviour");
        calibrationMetaLevel.uses(calibrationExtensions,
                "Loads and manages extension modules");

        // Core uses extensions during execution
        calibrationCore.uses(calibrationExtensions,
                "Uses extensions to customise calibration behaviour");

        calibrationCore.uses(baseApi,"");

        // Component View
        ComponentView calibrationLevelView = views.createComponentView(
                calibrationLevel,
                "calibration-level-components",
                "Internal component structure of the Calibration Level."
        );

        calibrationLevelView.add(calibrationCore);
        calibrationLevelView.add(calibrationMetaLevel);
        calibrationLevelView.add(calibrationExtensions);
        calibrationLevelView.add(developerExtensionApi);

        // External elements relevant for this level
        calibrationLevelView.add(abmUser);
        calibrationLevelView.add(abmDeveloper);
        calibrationLevelView.add(baseApi);
        calibrationLevelView.add(towerHandler);
        calibrationLevelView.add(dataHandler);



        // --- EXPORT ---
        WorkspaceUtils.saveWorkspaceToJson(workspace, new File("fasow-architecture.json"));
    }
}
