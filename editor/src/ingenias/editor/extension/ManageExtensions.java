package ingenias.editor.extension;

import ingenias.editor.GUIResources;
import ingenias.editor.IDEState;
import ingenias.editor.IDEUpdater;
import ingenias.editor.Log;
import ingenias.editor.ProfileManager;
import ingenias.editor.actions.HistoryManager;
import ingenias.editor.utils.DialogWindows;
import ingenias.editor.extension.BasicToolImp;

import java.awt.Frame;
import java.awt.event.ActionEvent;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JWindow;

public class ManageExtensions {

    private IDEState ids;
    private GUIResources resources;
    private IDEUpdater updater;

    public ManageExtensions(IDEState ids, GUIResources resources) {
        this(ids, resources, null);
    }

    public ManageExtensions(IDEState ids, GUIResources resources, IDEUpdater updater) {
        this.ids = ids;
        this.resources = resources;
        this.updater = updater;
    }

    public void addToolEntry(ingenias.editor.extension.BasicTool bt) {
        Log.getInstance().logSYS("Added new module with name \"" + bt.getName() +
                                 "\"");
        JMenuItem nentry = new JMenuItem(bt.getName());
        nentry.setToolTipText(bt.getDescription());
        nentry.setName(bt.getName()); // removeEntry finds it by its name, as its text may be translated
        resources.getTools().add(nentry);
        showWithItsProfiles(bt, nentry);
        HistoryManager.updateProperties(bt.getProperties(), ids);
        final BasicTool bt1 = bt;
        final IDEUpdater updater1 = updater;
        final Frame jf = resources.getMainFrame();
        nentry.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new RunToolSwingTask(bt1, ids, resources, updater1).execute();
                System.gc();
            }
        });
    }
    public void removeEntry(ingenias.editor.extension.BasicTool bt) {
        int k = 0;
        boolean found = false;
        JMenu entry = null;
        while (!found && k < resources.getCodeGenerator().getItemCount()) {
            entry = (JMenu) resources.getCodeGenerator().getItem(k);
            found = bt.getName().equals(entry.getName()); // its text may be translated
            if (!found) {
                k = k + 1;
            }
        }
        ;
        if (found) {
            resources.getCodeGenerator().remove(k);
        }
        found = false;
        JMenuItem tentry = null;
        k = 0;
        while (!found && k < resources.getTools().getItemCount()) {
            tentry = (JMenuItem) resources.getTools().getItem(k);
            found = bt.getName().equals(tentry.getName());
            if (!found) {
                k = k + 1;
            }
        }
        ;
        if (found) {
            resources.getTools().remove(k);
        }
    }

    public void addCGEntry(ingenias.editor.extension.BasicCodeGenerator bcg) {
        Log.getInstance().logSYS("Added new module with name \"" + bcg.getName() +
                                 "\"");
        JMenu nentry = new JMenu(bcg.getName());
        nentry.setName(bcg.getName()); // removeEntry finds it by its name, as its text may be translated
        JMenuItem generate = new JMenuItem("generate");
        nentry.add(generate);
        nentry.setToolTipText(bcg.getDescription());
        resources.getCodeGenerator().add(nentry);

        showWithItsProfiles(bcg, nentry);

        HistoryManager.updateProperties(bcg.getProperties(), ids);
        final BasicCodeGenerator bcg1 = bcg;
        final Frame jf = resources.getMainFrame();

        generate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new RunCodeGeneratorSwingTask(bcg1, ids, resources).execute();
                System.gc();
            }
        });

    }

    /**
     * Hides the menu entry of a module (tool or code generator) unless one of
     * its profiles is active (modules that are not ProfileAware are always
     * visible), and disables the Tools and Code Generator menus when the
     * active profile leaves them empty.
     */
    private void showWithItsProfiles(Object module, JMenuItem entry) {
        if (module instanceof ProfileAware) {
            String[] required = ((ProfileAware) module).getRequiredProfiles();
            entry.setVisible(ProfileManager.isAnyActive(required));
            ProfileManager.addListener(activeProfile -> {
                entry.setVisible(ProfileManager.isAnyActive(required));
                updateMenus();
            });
        }
        updateMenus();
    }

    private void updateMenus() {
        for (JMenu menu : new JMenu[] {resources.getTools(), resources.getCodeGenerator()}) {
            if (menu == null)
                continue;
            boolean any = false;
            for (int i = 0; i < menu.getItemCount(); i++)
                any = any || (menu.getItem(i) != null && menu.getItem(i).isVisible());
            menu.setEnabled(any);
        }
    }

    public void stopManager() {
        // TODO Auto-generated method stub

    }
}
