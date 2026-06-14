/* ===========================================================
 * Orson Charts : a 3D chart library for the Java(tm) platform
 * ===========================================================
 * 
 * (C)opyright 2013-present, by David Gilbert.  All rights reserved.
 * 
 * https://github.com/jfree/orson-charts
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * 
 * [Oracle and Java are registered trademarks of Oracle and/or its affiliates. 
 * Other names may be trademarks of their respective owners.]
 * 
 * If you do not wish to be bound by the terms of the GPL, an alternative
 * license is available to sponsors (higher tiers only) of the JFree projects.
 * For details, please see visit:
 *
 * https://github.com/sponsors/jfree
 * 
 */

package org.jfree.chart3d.graphics3d.swing;

import java.awt.Component;
import java.awt.event.InputEvent;
import java.util.Collections;
import java.util.EventObject;
import java.util.List;

/**
 * A custom event representing touch input on a component. This event
 * encapsulates all active touch points at a given moment, supporting
 * multi-touch gestures.
 * <br><br>
 * NOTE: This class is serializable, but the serialization format is subject 
 * to change in future releases and should not be relied upon for persisting 
 * instances of this class.
 */
@SuppressWarnings("serial")
public class TouchEvent extends EventObject {

    public enum Type {
        TOUCH_START,
        TOUCH_MOVE,
        TOUCH_END
    }

    private final Type type;

    private final List<TouchPoint> touchPoints;

    private final long when;

    private final int modifiers;

    public TouchEvent(Object source, Type type, List<TouchPoint> touchPoints,
            long when, int modifiers) {
        super(source);
        this.type = type;
        this.touchPoints = Collections.unmodifiableList(touchPoints);
        this.when = when;
        this.modifiers = modifiers;
    }

    public TouchEvent(Component source, Type type, List<TouchPoint> touchPoints) {
        this(source, type, touchPoints, System.currentTimeMillis(), 0);
    }

    public Type getType() {
        return this.type;
    }

    public List<TouchPoint> getTouchPoints() {
        return this.touchPoints;
    }

    public int getTouchCount() {
        return this.touchPoints.size();
    }

    public TouchPoint getTouchPoint(int index) {
        return this.touchPoints.get(index);
    }

    public long getWhen() {
        return this.when;
    }

    public int getModifiers() {
        return this.modifiers;
    }

    public boolean isShiftDown() {
        return (this.modifiers & InputEvent.SHIFT_MASK) != 0;
    }

    public boolean isControlDown() {
        return (this.modifiers & InputEvent.CTRL_MASK) != 0;
    }

    public boolean isAltDown() {
        return (this.modifiers & InputEvent.ALT_MASK) != 0;
    }

    @Override
    public String toString() {
        return "TouchEvent[type=" + this.type + ", touchCount=" 
                + this.touchPoints.size() + ", when=" + this.when + "]";
    }
}
