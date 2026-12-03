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
package ingenias.jade.comm;

/**
 *
 * started=true, finished=false. Counter initialised and waiting for the timeout to happen
 * started=true, finished=true. The timeout has happened.
 * started=false, finished=*, the timeout has not been initialised.
 *
 * @author idk
 *
 */
public class TimeoutController {
    Thread timeoutThread = null;
    long timeoutSlot = 0;
    boolean finished = true;
    boolean started = false;

    public TimeoutController() {};

    private synchronized void createThread() {
        started = true;
        finished = false;
        timeoutThread = new Thread("TimeOutController") {
            public void run() {
                try {
                    Thread.sleep(timeoutSlot);

                } catch (InterruptedException e) {
                }
                finished = true;
            }
        };
        timeoutThread.start();
    }

    public synchronized boolean isStarted() {
        return started;
    }

    public synchronized void stop() {
        if (started)
            timeoutThread.interrupt();
        finished = false;
        started = false;
    }

    public synchronized boolean isFinished() {
        return finished;
    }

    public synchronized void start(long c) {
        if (c <= 0)
            timeoutSlot = Long.MAX_VALUE;
        else
            this.timeoutSlot = c;
        if (!started || finished) {
            createThread();
        } else {
            stop();
            createThread();
        }
    }

}
