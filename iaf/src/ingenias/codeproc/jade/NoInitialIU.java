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

package ingenias.codeproc.jade;
/**
 * There was not an initial interaction unit. This means that in the definition of a
 * protocol, no interaction unit preceding all others could be detected.
 * The reason could be a loop.
 * @author Jorge
 *
 */
public class NoInitialIU extends Exception {

    public NoInitialIU() {
    }

    public NoInitialIU(String message) {
        super(message);
    }

    public NoInitialIU(String message, Throwable cause) {
        super(message, cause);
    }

    public NoInitialIU(Throwable cause) {
        super(cause);
    }
}