/*
    Copyright (C) 2007 Jorge Gomez Sanz
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic

    This file is part of INGENIAS Agent Framework, an agent infrastructure linked
    to the DTA Development Kit, and availabe at http://grasia.fdi.ucm.es/ingenias or
    http://ingenias.sourceforge.net.

    INGENIAS Agent Framework is free software; you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation; either version 2 of the License, or
    (at your option) any later version.

    INGENIAS Agent Framework is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with INGENIAS Agent Framework; if not, write to the Free Software
    Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA

*/

package ingenias.codeproc;

import ingenias.editor.Log;
import ingenias.editor.extension.BasicCodeGenerator;
import ingenias.exception.NotFound;
import ingenias.exception.NotInitialised;
import ingenias.exception.NullEntity;
import ingenias.generator.browser.Browser;
import ingenias.generator.browser.GraphAttribute;
import ingenias.generator.browser.GraphCollection;
import ingenias.generator.browser.GraphEntity;
import ingenias.generator.datatemplate.Repeat;
import ingenias.generator.datatemplate.Sequences;
import ingenias.generator.datatemplate.Var;

public class TestGenerator {

    private Browser browser;

    public TestGenerator(Browser browser) {
        this.browser = browser;
    }

    public void generateTests(Sequences p, BasicCodeGenerator generator) {
        try {
            GraphEntity[] testEntities = Utils
                                         .generateEntitiesOfType("Test", browser);

            for (GraphEntity test : testEntities) {
                Repeat testingDepl = new Repeat("testdefinition");
                p.addRepeat(testingDepl);
                testingDepl.add(new Var("test", Utils.replaceBadChars(test.getID())));
                addAgentIdsToBeLaunchedAtTest(testingDepl, test, generator, browser);
            }

        } catch (NotInitialised e) {
            e.printStackTrace();
        }

    }

    private void addAgentIdsToBeLaunchedAtTest(Repeat testingDepl,
            GraphEntity test, BasicCodeGenerator bcg, Browser browser) throws NotInitialised {
        GraphEntity[] deployPacks = Utils
                                    .generateEntitiesOfType("TestingPackage", browser);
        if (deployPacks.length > 0) {
            for (int k = 0; k < deployPacks.length; k++) {
                try {

                    GraphAttribute deplPackageAttr = deployPacks[k]
                                                     .getAttributeByName("TestingDeployment");
                    GraphAttribute testAttr = deployPacks[k].getAttributeByName("Tests");

                    if (deplPackageAttr != null) {
                        GraphEntity deplPackage = deplPackageAttr.getEntityValue();
                        if (deplPackage != null) {
                            Repeat depl = new Repeat("deploynode");
                            DeploymentGenerator.generateDeploymentPack(deplPackage, depl, bcg); // for build.xml script generation

                            if (testAttr != null &&
                                    testAttr.getCollectionValue() != null &&
                                    testAttr.getCollectionValue().size() > 0) {
                                GraphCollection tests = testAttr.getCollectionValue();

                                for (int j = 0; j < tests.size(); j++) {
                                    GraphEntity localTest = tests.getElementAt(j);
                                    if (localTest.equals(test)) {
                                        testingDepl.add(depl);
                                    }
                                }

                            } else {
                                bcg.fatalError();
                                Log.getInstance()
                                .logERROR("TestingPackage " + "\"" + deployPacks[k].getID() + "\"" + " has no tests: add the tests it must run to its Tests attribute", "", deployPacks[k].getID());
                            }
                        } else {
                            bcg.fatalError();
                            Log.getInstance()
                            .logERROR("TestingPackage " + "\"" + deployPacks[k].getID() + "\"" + " has no deployment: choose the DeploymentPackage the tests run on in its TestingDeployment attribute", "", deployPacks[k].getID());
                        };

                    }

                } catch (NullEntity e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }

    }

    /**
     *
     *
     * @param p
     * @throws NotInitialised
     */
    public  void generateTestingDeployment(Sequences p, BasicCodeGenerator bcg, Browser browser)
    throws NotInitialised {
        GraphEntity[] deployPacks = Utils
                                    .generateEntitiesOfType("TestingPackage", browser);
        String port = "60000";
        if (deployPacks.length > 0) {
            for (int k = 0; k < deployPacks.length; k++) {
                try {
                    Repeat testingDepl = new Repeat("testingnode");
                    p.addRepeat(testingDepl);

                    testingDepl.add(new Var("testingconfig", Utils.replaceBadChars(deployPacks[k].getID())));

                    GraphAttribute deplPackageAttr = deployPacks[k]
                                                     .getAttributeByName("TestingDeployment");
                    GraphAttribute testAttr = deployPacks[k].getAttributeByName("Tests");

                    if (deplPackageAttr != null) {
                        GraphEntity deplPackage = deplPackageAttr.getEntityValue();
                        Repeat depl = new Repeat("deploynode");
                        testingDepl.add(depl);
                        DeploymentGenerator.generateDeploymentPack(deplPackage, depl, bcg); // for build.xml script generation
                        if (deplPackage != null) {

                            if (testAttr != null && testAttr.getCollectionValue() != null && testAttr.getCollectionValue().size() > 0) {
                                GraphCollection tests = testAttr.getCollectionValue();

                                for (int j = 0; j < tests.size(); j++) {
                                    Repeat testRepeat = new Repeat("testunit");
                                    testingDepl.add(testRepeat);
                                    depl = new Repeat("deploynode");
                                    testRepeat.add(depl);
                                    DeploymentGenerator.generateDeploymentPack(deplPackage, depl, bcg); // for JUnit class initialization per test

                                    GraphEntity test = tests.getElementAt(j);
                                    testRepeat.add(new Var("test", Utils.replaceBadChars(test.getID())));
                                    GraphEntity[] relatedComponents = Utils.getRelatedElements(test, "UMLRealizes", "UMLRealizessource"); // the component realizes the test
                                    if (relatedComponents != null &&
                                            relatedComponents.length > 0) {
                                        if (relatedComponents.length > 1) {
                                            bcg.fatalError();
                                            Log.getInstance().logERROR("Test " + "\"" + test.getID() + "\"" + " is realized by more than one INGENIASComponent, but a test can only be implemented by one. Keep a single UMLRealizes", "", test.getID());
                                        } else {
                                            //String className=permfolder+"/ingenias/tests/"+test.getID()+".java";
                                            //testingDepl.add(new Var("classname",className));
                                            //analyzeComponent(relatedComponents[0], testRepeat);
                                            //DeploymentGenerator.generateDeploymentPack(deplPackage,
                                            //      testRepeat);
                                        }
                                    } else {
                                        if (relatedComponents != null &&
                                                relatedComponents.length > 0) {
                                            bcg.fatalError();
                                            Log.getInstance().logERROR("Test " + "\"" + test.getID() + "\"" + " is not realized by any INGENIASComponent. Realize it with one (UMLRealizes, Component Diagram)", "", test.getID());

                                        }
                                    }
                                }

                            } else {
                                bcg.fatalError();
                                Log.getInstance()
                                .logERROR("TestingPackage " + "\"" + deployPacks[k].getID() + "\"" + " has no tests: add the tests it must run to its Tests attribute", "", deployPacks[k].getID());
                            }
                        } else {
                            bcg.fatalError();
                            Log.getInstance()
                            .logERROR("TestingPackage " + "\"" + deployPacks[k].getID() + "\"" + " has no deployment: choose the DeploymentPackage the tests run on in its TestingDeployment attribute", "", deployPacks[k].getID());
                        };

                    }

                } catch (NullEntity e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }

    }

    private  void analyzeComponent(GraphEntity component, Repeat testingDepl, BasicCodeGenerator bcg) throws Exception {
        GraphAttribute files;
        try {
            files = component.getAttributeByName("Files");
        } catch (NotFound e) {
            Log.getInstance().logERROR("INGENIASComponent " + "\"" + component.getID() + "\"" + " has no Files attribute, so the generator cannot know which Java file implements each application it realizes. Open its properties and add a FileSpecPatternMapping (or FileSpecMapping) to Files", "", component.getID());
            bcg.fatalError();
            throw e;
        }
        GraphCollection gc;
        try {
            gc = files.getCollectionValue();
        } catch (NullEntity e) {
            Log.getInstance().logERROR("INGENIASComponent " + "\"" + component.getID() + "\"" + " has an empty Files list: the generator needs it to know which Java file implements each application the component realizes. Open its properties and add to Files a FileSpecPatternMapping (or FileSpecMapping) whose Entity is the application and whose File is its Java file", "", component.getID());
            bcg.fatalError();
            throw e;
        }
        if (gc.size() > 1 || gc.size() == 0) {
            Log.getInstance().logERROR("INGENIASComponent " + "\"" + component.getID() + "\"" + " implements a test, so its Files must map exactly one Java file, but it maps " + gc.size() + ". Leave a single FileSpecMapping", "", component.getID());
            bcg.fatalError();
            throw new Exception();

        }
        boolean itis = false;
        int j = 0;
        while (j < gc.size()) {
            GraphEntity filespec = null;
            try {
                filespec = gc.getElementAt(j);
                if (filespec.getType().equals("FileSpecMapping")) {
                    String fileEntity = filespec.getAttributeByName("Entity").getEntityValue().getID();
                    if (filespec.getAttributeByName("File") == null || filespec.getAttributeByName("File").getSimpleValue() == null) {
                        Log.getInstance().logERROR("INGENIASComponent " + "\"" + component.getID() + "\"" + " has a file mapping with an empty File: write the path of the Java file of the mapped element", "", component.getID());
                        bcg.fatalError();
                        throw new Exception();
                    }
                    String filePath = filespec.getAttributeByName("File").getSimpleValue();
                    if (filePath == null) {
                        Log.getInstance().logERROR("INGENIASComponent " + "\"" + component.getID() + "\"" + " has a file mapping with an empty File: write the path of the Java file of the mapped element", "", component.getID());
                        bcg.fatalError();
                        throw new Exception();
                    }

                    filePath = filePath.replace('\\', '/');
                    String path = filePath.substring(filePath.indexOf('/'));
                    path = path.substring(1, path.indexOf('.'));
                    String className = path.replace("/", ".");
                    testingDepl.add(new Var("classname", className));
                }
                j++;
            } catch (NullEntity e) {
                Log.getInstance().logERROR("INGENIASComponent " + "\"" + component.getID() + "\"" + " has an entry in Files without Entity: every file mapping must say which application it maps. Open that entry and choose the application in its Entity attribute, or remove it", "", component.getID());
                bcg.fatalError();
                throw e;
            } catch (NotFound e) {
                e.printStackTrace();
                throw e;
            }

        }
    }
}
