/*
    Copyright (C) 2005 Jorge Gomez Sanz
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

package ingenias.jade.comm;

import ingenias.editor.entities.MentalEntity;
import ingenias.editor.entities.RuntimeFact;
import ingenias.editor.entities.StackEntry;
import ingenias.jade.EventManager;
import ingenias.jade.JADEAgent;
import ingenias.jade.graphics.MainInteractionManager;
import ingenias.jade.mental.MentalUtils;
import ingenias.testing.DebugUtils;
import ingenias.testing.TestUtils;
import ingenias.testing.VerificationFailure;
import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.ParallelBehaviour;
import jade.core.behaviours.ReceiverBehaviour;
import jade.core.behaviours.SequentialBehaviour;
import jade.core.behaviours.ReceiverBehaviour.NotYetReady;
import jade.core.behaviours.ReceiverBehaviour.TimedOut;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import jade.util.leap.Serializable;

import java.lang.reflect.Field;
import java.util.Vector;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.converters.Converter;
import com.thoughtworks.xstream.converters.MarshallingContext;
import com.thoughtworks.xstream.converters.UnmarshallingContext;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.HierarchicalStreamWriter;
import com.thoughtworks.xstream.io.xml.DomDriver;

/**
 * This is an utility class designed to create the different communicative acts an agent may
 * need in a conversation.
 *
 * @author jj
 *
 */
public class CommActCreator {

    /**
     * Creates an XStream instance configured for Java 9+ module encapsulation.
     * java.util.Properties (and subclasses such as jade.util.leap.Properties) cannot be
     * serialized via reflection in Java 9+ because Hashtable internals are sealed by the
     * module system. This factory registers a converter that uses only the public
     * Properties API (stringPropertyNames / getProperty / setProperty).
     */
    public static XStream createXStream() {
        XStream xs = new XStream(new DomDriver());
        // Allow all ingenias.* and jade.* types for deserialization.
        // XStream 1.4.18+ blocks all types by default; this framework uses XStream
        // only for internal agent-to-agent messaging so broad trust is appropriate.
        xs.addPermission(com.thoughtworks.xstream.security.AnyTypePermission.ANY);
        xs.registerConverter(new Converter() {
            @Override
            public boolean canConvert(Class type) {
                return java.util.Properties.class.isAssignableFrom(type);
            }
            @Override
            public void marshal(Object source, HierarchicalStreamWriter writer,
                                MarshallingContext context) {
                java.util.Properties props = (java.util.Properties) source;
                for (String key : props.stringPropertyNames()) {
                    writer.startNode("property");
                    writer.addAttribute("key", key);
                    writer.setValue(props.getProperty(key));
                    writer.endNode();
                }
            }
            @Override
            public Object unmarshal(HierarchicalStreamReader reader,
                                    UnmarshallingContext context) {
                java.util.Properties props;
                try {
                    props = (java.util.Properties)
                            context.getRequiredType().getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    props = new java.util.Properties();
                }
                while (reader.hasMoreChildren()) {
                    reader.moveDown();
                    String key = reader.getAttribute("key");
                    String value = reader.getValue();
                    if (key != null) props.setProperty(key, value);
                    reader.moveUp();
                }
                return props;
            }
        }, XStream.PRIORITY_VERY_HIGH);
        xs.registerConverter(
        new com.thoughtworks.xstream.converters.collections.AbstractCollectionConverter(xs.getMapper()) {
            @Override
            public boolean canConvert(Class type) {
                return java.util.Vector.class.isAssignableFrom(type)
                       && type != java.util.Vector.class;
            }
            @Override
            public void marshal(Object source, HierarchicalStreamWriter writer,
                                MarshallingContext context) {
                java.util.Vector<?> v = (java.util.Vector<?>) source;
                if (source instanceof ingenias.editor.TypedVector) {
                    Class<?> et = ((ingenias.editor.TypedVector) source).getType();
                    if (et != null) {
                        writer.startNode("element-type");
                        writer.setValue(et.getName());
                        writer.endNode();
                    }
                }
                for (int i = 0; i < v.size(); i++) {
                    writeCompleteItem(v.get(i), context, writer);
                }
            }
            @Override
            public Object unmarshal(HierarchicalStreamReader reader,
                                    UnmarshallingContext context) {
                Class<?> elementType = Object.class;
                java.util.List<Object> pendingItems = new java.util.ArrayList<>();
                while (reader.hasMoreChildren()) {
                    reader.moveDown();
                    if ("element-type".equals(reader.getNodeName())) {
                        try { elementType = Class.forName(reader.getValue()); } catch (Exception e) {}
                    } else {
                        pendingItems.add(readBareItem(reader, context, new java.util.Vector()));
                    }
                    reader.moveUp();
                }
                java.util.Vector result;
                try {
                    result = (java.util.Vector) context.getRequiredType()
                             .getDeclaredConstructor(Class.class).newInstance(elementType);
                } catch (Exception e) {
                    result = new java.util.Vector();
                }
                for (Object item : pendingItems) {
                    result.add(item);
                }
                return result;
            }
        }, XStream.PRIORITY_VERY_HIGH);
        return xs;
    }

    /**
     * It produces an INFORM speech act to be recieved by a set of agents. The content
     * of the message is a string.
     *
     * @param ag The agent sending the message
     * @param receiver The IDs of the agents receiving the message
     * @param CID The conversation id
     * @param seqcode The state of the conversation this message refers to
     * @param protocol The name of the protocol
     * @param content The message content
     * @return
     */
    public static Vector generateSString(JADEAgent ag,
                                         AID[] receiver,
                                         String CID,
                                         String seqcode,
                                         String protocol,
                                         String content) {
        Vector acts = new Vector();
        //System.out.println(ag.getAID().getName()+" received "+seqcode);
        ACLMessage message2BSend = new ACLMessage(ACLMessage.INFORM);

        for (int k = 0; k < receiver.length; k++) {
            if (!ag.getAID().equals(receiver[k])) { // To avoid sending messages to itself
                message2BSend.addReceiver(receiver[k]);

                //  System.out.println("Sending to "+receiver[k]);
            }
        }

        message2BSend.setContent(content);
        message2BSend.addUserDefinedParameter("sequence", seqcode);
        message2BSend.setProtocol(protocol);
        message2BSend.setConversationId(CID);

        jade.core.behaviours.SenderBehaviour send =
            new jade.core.behaviours.SenderBehaviour(ag, message2BSend);

        acts.add(send);

        ag.addBehaviour(send);
        EventManager.getInstance().messageDelivered(ag.getLocalName(), ag.getClass().getName().substring(0, ag.getClass().getName().indexOf("JADE")), message2BSend);

        return acts;
    }

    /**
     * It generates an INFORM speech act. The content is a java object which can be serialized.
     * This method is used to supply the initial list of actors to all participants and to
     * encapsulate the different mental entities to be sent along the interaction.
     *
     * @param ag The agent sending the message
     * @param roles
     * @param receiver The IDs of the agents receiving the message
     * @param CID The conversation id
     * @param seqcode The state of the conversation this message refers to
     * @param protocol The name of the protocol
     * @param content The message content
     * @return
     */
    public static Vector generateSObject(final JADEAgent ag,
                                         final Vector<String> roles, AID[] receiver,
                                         final String CID,
                                         final String seqcode,
                                         final String protocol,
                                         java.io.Serializable content) {
        Vector acts = new Vector();

        Field [] fields = content.getClass().getFields();
        String fieldNotSerializable = "";
        Vector<Class> verifiedClasses = new Vector<Class>();
        verifiedClasses.add(content.getClass());
        try {
            TestUtils.verifyFields(content.getClass(), content, verifiedClasses);
        } catch (VerificationFailure e) {
            throw new RuntimeException(e.getMessage());
        }

        //    new Exception().printStackTrace();
        //System.out.println(ag.getAID().getName()+" received "+seqcode);
        String receivers = "";
        for (AID creceiver : receiver) {
            receivers = receivers + creceiver.getName() + ",";
        }
        final String freceivers = receivers;
        if (seqcode.equalsIgnoreCase("AgenteDesconocidoUI")) {
            int j = 0;
            j = j + 1;
        }

        jade.core.behaviours.ParallelBehaviour pbehabior = new jade.core.behaviours.ParallelBehaviour(ag, ParallelBehaviour.WHEN_ALL);
        for (int k = 0; k < receiver.length; k++) {
            final ACLMessage message2BSend = new ACLMessage(ACLMessage.INFORM);
            message2BSend.addReceiver(receiver[k]);
            //  try {
            message2BSend.addUserDefinedParameter("sequence", seqcode);
            message2BSend.addUserDefinedParameter("requestedRole", roles.elementAt(k));
            /*if (roles.elementAt(k).equalsIgnoreCase("SupervisorInterestedInReputationRole")){
             throw new RuntimeException("Enviando reputation role!!!");
            }*/
            message2BSend.setProtocol(protocol);
            message2BSend.setConversationId(CID);

            //System.out.println(ag.getLocalName()+"::::: Enviando "+CID+" seq:"+seqcode+" y role: "+roles.elementAt(k)+" protocolo "+protocol+" a "+receiver[k].getLocalName());
            if (content instanceof Vector) {
                for (Object obj : (Vector)content) {
                    if (obj instanceof RuntimeFact) {
                        MentalUtils.addStackEntry((RuntimeFact) obj, "Transferred", CID + ":" + protocol, ag.getLocalName());
                    }
                }
            }
            String messageXML = "";
            XStream xs = createXStream();
            messageXML = xs.toXML(content);
            final String deliveredRole = roles.elementAt(k);
            //System.out.println(ag.getLocalName()+":::::"+CID+" enviando "+seqcode+" esperando "+);

            message2BSend.setContent(messageXML);
            jade.core.behaviours.SenderBehaviour send =
                new jade.core.behaviours.SenderBehaviour(ag, message2BSend);

            jade.core.behaviours.OneShotBehaviour after = new jade.core.behaviours.OneShotBehaviour(ag) {
                @Override
                public void action() {
                    //          System.out.println(ag.getLocalName()+"::::: Ya enviado "+CID+" seq:"+seqcode+" y role: "+deliveredRole+" protocolo "+protocol+" a ");
                    EventManager.getInstance().messageDelivered(ag.getLocalName(), ag.getClass().getName().substring(0, ag.getClass().getName().indexOf("JADE")), message2BSend);
                }
            };
            after.setBehaviourName("Waiting for the message to be delivered");

            SequentialBehaviour seq = new SequentialBehaviour();
            seq.setBehaviourName("Delivering message");
            seq.addSubBehaviour(send);
            seq.addSubBehaviour(after);
            pbehabior.addSubBehaviour(seq);
            /*} catch (java.io.IOException ioe) {
                ioe.printStackTrace();
            }*/
        }
        acts.add(pbehabior);
        ag.addBehaviour(pbehabior);

        //ingenias.jade.graphics.MainInteractionManager.logInteraction("Sending message to "+receivers+" with content "+content,ag.getName(),CID);
        return acts;
    }

    /**
     * It produces a receiver behavior specialised to attend only to messages with a concrete
     * conversation ID, following a determined protocol, and referring to a specific state.
     * New behaviors are added automatically to the agent and returned as result.
     *
     * @param ag The agent which will add the receiver behavior
     * @param CID The conversation id
     * @param seqcode The state of the interaction to be considered
     * @param protocol The name of the protocol followed
     * @param options The states that will follow seqcode if the receiver behavior is executed succesfully
     * @param sb The state behavior encapsulating the message interchange behavior for this converstaion
     * @return The new behaviors added.
     */
    public static Vector<jade.core.behaviours.SequentialBehaviour>  generateR(final Agent ag,
            final String CID,
            final String seqcode,
            final String protocol,
            final String roleToPlay,
            String[] options,
            StateBehavior sb,
            int multiple,
            long timeout
                                                                             ) {

        final String _protocol = protocol;
        final String _CID = CID;
        final String _seqcode = seqcode;
        final String[] _options = options;
        final DefaultCommControl _dcc = sb.getDCC();
        final StateBehavior _sb = sb;

        if (timeout <= 0) {
            timeout = -1;
        }

        Vector acts = new Vector();

//      System.out.println(ag.getLocalName()+" esperando "+_seqcode+" y role "+roleToPlay+" protocolo "+protocol);

        // Receive a message to start interaction
        // First message contains the actor list
        MessageTemplate.MatchExpression me = new MessageTemplate.MatchExpression() {
            public boolean match(ACLMessage mes) {
                // Be careful with reception of sync messages as conventional messages

                return mes.getProtocol() != null && mes.getProtocol().equals(_protocol) &&
                       mes.getConversationId() != null &&
                       mes.getConversationId().equals(_CID) &&
                       mes.getContent() != null &&
                       mes.getUserDefinedParameter("sequence") != null &&
                       mes.getUserDefinedParameter("sequence").equals(_seqcode) &&
                       mes.getUserDefinedParameter("requestedRole") != null &&
                       mes.getUserDefinedParameter("requestedRole").equals(roleToPlay);
            };
        };

        MessageTemplate mt = new MessageTemplate(me);
        EventManager.getInstance().waitingForNextMessageInSequence(ag.getLocalName(),
                ag.getClass().getName().substring(0, ag.getClass().getName().indexOf("JADE")),
                CID, seqcode);

        jade.core.behaviours.SequentialBehaviour seqBehavior =
            new jade.core.behaviours.SequentialBehaviour(ag);
        acts.add(seqBehavior);
        seqBehavior.setBehaviourName("Expecting to receive " + CID + " at state " + seqcode + " as role " + roleToPlay);
        jade.core.behaviours.ParallelBehaviour parBehavior =
            new jade.core.behaviours.ParallelBehaviour(ag, jade.core.behaviours.ParallelBehaviour.WHEN_ALL);
        parBehavior.setBehaviourName("Multiple reception");
        seqBehavior.addSubBehaviour(parBehavior);

        final Vector<jade.core.behaviours.ReceiverBehaviour> receiverBehaviors = new Vector<jade.core.behaviours.ReceiverBehaviour>();

        for (int k = 0; k < multiple; k++) {

            jade.core.behaviours.ReceiverBehaviour rec = new jade.core.behaviours.
            ReceiverBehaviour(ag, timeout, mt);
            rec.setBehaviourName("Reception act " + k);
            parBehavior.addSubBehaviour(rec);

            receiverBehaviors.add(rec);
        }

        jade.core.behaviours.SimpleBehaviour sbeh = new jade.core.behaviours.
        SimpleBehaviour(ag) {
            private boolean done = false;
            public void action() {
                Vector<ACLMessage> received = new Vector<ACLMessage>();

                for (jade.core.behaviours.ReceiverBehaviour recB : receiverBehaviors) {
                    try {
                        received.add(recB.getMessage());
                        //DebugUtils.logEvent("MessageReceived", new String[]{protocol,CID,seqcode,recB.getMessage().getSender().getLocalName(),ag.getLocalName()});
                        EventManager.getInstance().receivedMessageInSequence(ag.getLocalName(),
                                ag.getClass().getName().substring(0, ag.getClass().getName().indexOf("JADE")), recB.getMessage());
                        // OK. Message received within timeout.
                    } catch (ReceiverBehaviour.TimedOut rbte) {
                        // No message received so far from that behavior
                        rbte.printStackTrace();
                    } catch (ReceiverBehaviour.NotYetReady ex) {
                        ex.printStackTrace();
                    }
                }

                if (received.size() == 0) {
                    _sb.abortDueTimeout();
                } else {
                    _dcc.notifyNewMessage(received, _options, _sb);
                }

                _sb.restart(); // To ensure the changes are processed, just in case
                // the behavior codifying the transitions is blocked.

                //           System.err.println("notified ");
                done = true;

            }

            public boolean done() {
                return done;
            }
        };

        sbeh.setBehaviourName("Process received messages");

        seqBehavior.addSubBehaviour(sbeh);
        ag.addBehaviour(seqBehavior);

        return acts;
    }

    /**
     * It produces a generic receiver behavior. It does not consider a concrete
     * conversation id. It is used to start conversations with
     * other agents when the agent is a collaborator. As soon as the state behavior
     * of a collaborator is initialised, it invokes this method to catch the message
     * sent by the initiator.
     * <p>
     * New behaviors are added automatically to the agent and returned as result.
     *
     *
     * @param ag The agent receiving the message
     * @param protocol The protocol id
     * @param seqcode The sequence to be expecting to. In general it is "enable"
     * @param options The states to be followed by this one
     * @param sb The state behavior that contains the protocol implementation
     * @return The receiving actions added to the agent behavior
     */
    public static Vector generateRWithoutCID(
        final JADEAgent ag,
        final String protocol,
        final String seqcode,
        final String roleToPlay,
        String[] options,
        StateBehavior sb) {
        final String _protocol = protocol;
        final String _seqcode = "enable";
        final String[] _options = options;
        final DefaultCommControl _dcc = sb.getDCC();
        final StateBehavior _sb = sb;
        Vector acts = new Vector();
        // Receive a message to start interaction
        // First message contains the actor list
        MessageTemplate.MatchExpression me = new MessageTemplate.MatchExpression() {
            public boolean match(ACLMessage mes) {
                // Be careful with reception of sync messages as conventional messages
                return mes.getProtocol() != null && mes.getProtocol().equals(_protocol) &&
                       mes.getContent() != null &&
                       mes.getUserDefinedParameter("sequence") != null &&
                       mes.getUserDefinedParameter("sequence").equals(_seqcode) &&
                       mes.getUserDefinedParameter("requestedRole") != null &&
                       mes.getUserDefinedParameter("requestedRole").equals(roleToPlay);

            };
        };

        MessageTemplate mt = new MessageTemplate(me);

        jade.core.behaviours.SequentialBehaviour seqBehavior =
            new jade.core.behaviours.SequentialBehaviour(ag);

        final jade.core.behaviours.ReceiverBehaviour rec = new jade.core.behaviours.
        ReceiverBehaviour(ag, -1, mt);

        jade.core.behaviours.SimpleBehaviour sbeh = new jade.core.behaviours.
        SimpleBehaviour(ag) {
            private boolean done = false;
            public void action() {
                try {
                    EventManager.getInstance().receivedMessageToStartACollaboration(ag.getLocalName(),
                            ag.getClass().getName().substring(0, ag.getClass().getName().indexOf("JADE")),
                            rec.getMessage(), protocol);

                    //DebugUtils.logEvent("CollaborationRequestReceived", new String[]{protocol,seqcode,rec.getMessage().getSender().getLocalName(),ag.getLocalName()});
                    //MainInteractionManager.logInteraction("Received messages for protocol "+protocol+"("+seqcode+") from "+rec.getMessage().getSender().getLocalName(),ag.getLocalName(),protocol);
                    Vector<ACLMessage> messages = new Vector<ACLMessage>();
                    messages.add(rec.getMessage());
                    _dcc.notifyNewMessage(messages, _options, _sb);
                    _sb.setConversationID(rec.getMessage().getConversationId());
                    done = true;
                    _sb.restart(); // To ensure the changes are processed, just in case
                    // the behavior codifying the transitions is blocked.
                } catch (jade.core.behaviours.ReceiverBehaviour.NotYetReady nyr) {
                    nyr.printStackTrace();
                } catch (jade.core.behaviours.ReceiverBehaviour.TimedOut to) {
                    to.printStackTrace();
                }

            }

            public boolean done() {
                return done;
            }

        };

        seqBehavior.addSubBehaviour(rec);
        seqBehavior.addSubBehaviour(sbeh);
        acts.add(rec);
        ag.addBehaviour(seqBehavior);
        return acts;
    }

}