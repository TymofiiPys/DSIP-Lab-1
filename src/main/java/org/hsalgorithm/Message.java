package org.hsalgorithm;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class Message {
    private int id;
    private Flag flag;
    private int hopCount;
    private Direction from;

    public Message(int id, Flag flag, int hopCount) {
        this.id = id;
        this.flag = flag;
        this.hopCount = hopCount;
    }
}
