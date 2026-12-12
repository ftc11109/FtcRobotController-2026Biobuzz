package org.firstinspires.ftc.teamcode;

public class RobotData {
    public static enum ALLIANCES {
        RED("RED"),
        BLUE("BLUE");
        private final String name;

        private ALLIANCES(String name) {
            this.name = name;
        }
        public String getName() {
            return this.name;
        }
    }
    public static ALLIANCES ALLIANCE = ALLIANCES.RED;
}
