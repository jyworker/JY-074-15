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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jfree.chart3d.graphics3d.Offset2D;
import org.jfree.chart3d.internal.Args;

/**
 * Handles touch gesture recognition for a {@link Panel3D}. This handler
 * processes {@link TouchEvent}s and translates them into view manipulations
 * such as:
 * <ul>
 *   <li>Pinch-to-zoom (two fingers): scales the viewing distance (rho)</li>
 *   <li>Two-finger rotation: rolls the view point around the viewing axis</li>
 *   <li>Single-finger drag: pans the view point left/right and up/down</li>
 * </ul>
 * Jitter thresholds are applied to prevent unintended gesture recognition
 * from small, unintended movements.
 */
public class TouchGestureHandler implements TouchListener {

    private final Panel3D panel;

    private final Map<Integer, TouchPoint> activeTouches;

    private double initialDistance;

    private double initialAngle;

    private double initialRho;

    private double initialRoll;

    private double initialPanX;

    private double initialPanY;

    private double initialTranslateDx;

    private double initialTranslateDy;

    private double touchStartCentroidX;

    private double touchStartCentroidY;

    private boolean gestureInProgress;

    public enum GestureMode {
        NONE,
        SINGLE_FINGER_PAN,
        TWO_FINGER_ZOOM,
        TWO_FINGER_ROTATE,
        TWO_FINGER_TRANSLATE
    }

    private GestureMode currentMode;

    private double panJitterThreshold = 3.0;

    private double zoomJitterThreshold = 2.0;

    private double rotationJitterThreshold = 0.02;

    private double zoomSensitivity = 1.0;

    private double rotationSensitivity = 1.0;

    private double panSensitivity = Math.PI / 120;

    private boolean twoFingerTranslateMode = false;

    public TouchGestureHandler(Panel3D panel) {
        Args.nullNotPermitted(panel, "panel");
        this.panel = panel;
        this.activeTouches = new HashMap<>();
        this.currentMode = GestureMode.NONE;
        this.gestureInProgress = false;
    }

    public double getPanJitterThreshold() {
        return panJitterThreshold;
    }

    public void setPanJitterThreshold(double threshold) {
        this.panJitterThreshold = threshold;
    }

    public double getZoomJitterThreshold() {
        return zoomJitterThreshold;
    }

    public void setZoomJitterThreshold(double threshold) {
        this.zoomJitterThreshold = threshold;
    }

    public double getRotationJitterThreshold() {
        return rotationJitterThreshold;
    }

    public void setRotationJitterThreshold(double threshold) {
        this.rotationJitterThreshold = threshold;
    }

    public double getZoomSensitivity() {
        return zoomSensitivity;
    }

    public void setZoomSensitivity(double sensitivity) {
        this.zoomSensitivity = sensitivity;
    }

    public double getRotationSensitivity() {
        return rotationSensitivity;
    }

    public void setRotationSensitivity(double sensitivity) {
        this.rotationSensitivity = sensitivity;
    }

    public double getPanSensitivity() {
        return panSensitivity;
    }

    public void setPanSensitivity(double sensitivity) {
        this.panSensitivity = sensitivity;
    }

    public boolean isTwoFingerTranslateMode() {
        return twoFingerTranslateMode;
    }

    public void setTwoFingerTranslateMode(boolean twoFingerTranslate) {
        this.twoFingerTranslateMode = twoFingerTranslate;
    }

    public GestureMode getCurrentMode() {
        return currentMode;
    }

    public boolean isGestureInProgress() {
        return gestureInProgress;
    }

    @Override
    public void touchStarted(TouchEvent e) {
        List<TouchPoint> points = e.getTouchPoints();
        for (TouchPoint tp : points) {
            this.activeTouches.put(tp.getId(), tp);
        }
        updateGestureState();
    }

    @Override
    public void touchMoved(TouchEvent e) {
        List<TouchPoint> points = e.getTouchPoints();
        for (TouchPoint tp : points) {
            this.activeTouches.put(tp.getId(), tp);
        }

        if (this.activeTouches.size() == 1) {
            handleSingleFingerPan();
        } else if (this.activeTouches.size() == 2) {
            handleTwoFingerGesture();
        }
    }

    @Override
    public void touchEnded(TouchEvent e) {
        List<TouchPoint> points = e.getTouchPoints();
        for (TouchPoint tp : points) {
            if (tp.getState() == TouchPoint.State.RELEASED) {
                this.activeTouches.remove(tp.getId());
            }
        }
        updateGestureState();

        if (this.activeTouches.isEmpty()) {
            resetGestureState();
        } else if (this.activeTouches.size() == 1) {
            TouchPoint remaining = this.activeTouches.values().iterator().next();
            this.initialPanX = remaining.getX();
            this.initialPanY = remaining.getY();
            this.currentMode = GestureMode.NONE;
            this.gestureInProgress = false;
        }
    }

    private void updateGestureState() {
        if (this.activeTouches.size() == 1) {
            TouchPoint tp = this.activeTouches.values().iterator().next();
            this.initialPanX = tp.getX();
            this.initialPanY = tp.getY();
            this.currentMode = GestureMode.SINGLE_FINGER_PAN;
        } else if (this.activeTouches.size() == 2) {
            TouchPoint[] pts = this.activeTouches.values().toArray(
                    new TouchPoint[0]);
            this.initialDistance = pts[0].distanceTo(pts[1]);
            this.initialAngle = calculateAngle(pts[0], pts[1]);
            this.initialRho = this.panel.getViewPoint().getRho();
            this.initialRoll = this.panel.getViewPoint().calcRollAngle();

            this.touchStartCentroidX = (pts[0].getX() + pts[1].getX()) / 2.0;
            this.touchStartCentroidY = (pts[0].getY() + pts[1].getY()) / 2.0;

            Offset2D offset = this.panel.getDrawable().getTranslate2D();
            this.initialTranslateDx = offset.getDX();
            this.initialTranslateDy = offset.getDY();

            this.currentMode = GestureMode.NONE;
            this.gestureInProgress = false;
        } else {
            this.currentMode = GestureMode.NONE;
            this.gestureInProgress = false;
        }
    }

    private void handleSingleFingerPan() {
        TouchPoint tp = this.activeTouches.values().iterator().next();
        double dx = tp.getX() - this.initialPanX;
        double dy = tp.getY() - this.initialPanY;

        double distance = Math.sqrt(dx * dx + dy * dy);
        if (!this.gestureInProgress && distance < this.panJitterThreshold) {
            return;
        }

        if (!this.gestureInProgress) {
            this.gestureInProgress = true;
            this.currentMode = GestureMode.SINGLE_FINGER_PAN;
        }

        if (this.currentMode == GestureMode.SINGLE_FINGER_PAN) {
            this.panel.getViewPoint().panLeftRight(-dx * this.panSensitivity);
            this.panel.getViewPoint().moveUpDown(-dy * this.panSensitivity);
            this.panel.repaint();
            this.initialPanX = tp.getX();
            this.initialPanY = tp.getY();
        }
    }

    private void handleTwoFingerGesture() {
        TouchPoint[] pts = this.activeTouches.values().toArray(new TouchPoint[0]);
        double currentDistance = pts[0].distanceTo(pts[1]);
        double currentAngle = calculateAngle(pts[0], pts[1]);

        double distanceDelta = currentDistance - this.initialDistance;
        double angleDelta = normalizeAngle(currentAngle - this.initialAngle);

        double currentCentroidX = (pts[0].getX() + pts[1].getX()) / 2.0;
        double currentCentroidY = (pts[0].getY() + pts[1].getY()) / 2.0;
        double centroidDx = currentCentroidX - this.touchStartCentroidX;
        double centroidDy = currentCentroidY - this.touchStartCentroidY;

        if (!this.gestureInProgress) {
            boolean zoomTriggered = Math.abs(distanceDelta) 
                    >= this.zoomJitterThreshold;
            boolean rotateTriggered = Math.abs(angleDelta) 
                    >= this.rotationJitterThreshold;
            boolean translateTriggered = this.twoFingerTranslateMode
                    && Math.sqrt(centroidDx * centroidDx + centroidDy * centroidDy) 
                    >= this.panJitterThreshold;

            if (zoomTriggered && Math.abs(distanceDelta) >= Math.abs(angleDelta * 50)
                    && (!translateTriggered || Math.abs(distanceDelta) 
                    >= Math.sqrt(centroidDx * centroidDx + centroidDy * centroidDy))) {
                this.currentMode = GestureMode.TWO_FINGER_ZOOM;
                this.gestureInProgress = true;
            } else if (rotateTriggered && Math.abs(angleDelta * 50) >= Math.abs(distanceDelta)
                    && (!translateTriggered || Math.abs(angleDelta * 50) 
                    >= Math.sqrt(centroidDx * centroidDx + centroidDy * centroidDy))) {
                this.currentMode = GestureMode.TWO_FINGER_ROTATE;
                this.gestureInProgress = true;
            } else if (translateTriggered) {
                this.currentMode = GestureMode.TWO_FINGER_TRANSLATE;
                this.gestureInProgress = true;
            } else {
                return;
            }
        }

        switch (this.currentMode) {
            case TWO_FINGER_ZOOM:
                applyZoom(currentDistance);
                break;
            case TWO_FINGER_ROTATE:
                applyRotation(currentAngle);
                break;
            case TWO_FINGER_TRANSLATE:
                applyTranslate(currentCentroidX, currentCentroidY);
                break;
            default:
                break;
        }
    }

    private void applyZoom(double currentDistance) {
        if (this.initialDistance <= 0) {
            return;
        }
        double scaleFactor = currentDistance / this.initialDistance;
        scaleFactor = Math.pow(scaleFactor, this.zoomSensitivity);
        double newRho = this.initialRho / scaleFactor;

        double maxViewingDistance = this.panel.getMaxViewingDistanceMultiplier()
                * this.panel.getMinViewingDistance();
        newRho = Math.max(this.panel.getMinViewingDistance(),
                Math.min(maxViewingDistance, newRho));

        this.panel.getViewPoint().setRho(newRho);
        this.panel.repaint();
    }

    private void applyRotation(double currentAngle) {
        double angleDelta = normalizeAngle(currentAngle - this.initialAngle);
        double rotated = angleDelta * this.rotationSensitivity;
        this.panel.getViewPoint().roll(rotated);
        this.panel.repaint();
        this.initialAngle = currentAngle;
    }

    private void applyTranslate(double centroidX, double centroidY) {
        double dx = centroidX - this.touchStartCentroidX;
        double dy = centroidY - this.touchStartCentroidY;
        Offset2D newOffset = new Offset2D(
                this.initialTranslateDx + dx,
                this.initialTranslateDy + dy);
        this.panel.getDrawable().setTranslate2D(newOffset);
        this.panel.repaint();
    }

    private double calculateAngle(TouchPoint p1, TouchPoint p2) {
        double dx = p2.getX() - p1.getX();
        double dy = p2.getY() - p1.getY();
        return Math.atan2(dy, dx);
    }

    private double normalizeAngle(double angle) {
        while (angle > Math.PI) {
            angle -= 2 * Math.PI;
        }
        while (angle < -Math.PI) {
            angle += 2 * Math.PI;
        }
        return angle;
    }

    private void resetGestureState() {
        this.activeTouches.clear();
        this.currentMode = GestureMode.NONE;
        this.gestureInProgress = false;
        this.initialDistance = 0;
        this.initialAngle = 0;
        this.initialRho = 0;
        this.initialRoll = 0;
        this.initialPanX = 0;
        this.initialPanY = 0;
        this.initialTranslateDx = 0;
        this.initialTranslateDy = 0;
        this.touchStartCentroidX = 0;
        this.touchStartCentroidY = 0;
    }
}
