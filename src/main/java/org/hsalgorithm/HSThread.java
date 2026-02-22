package org.hsalgorithm;

import lombok.Setter;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class HSThread extends Thread {
    private final int threadId;
    private Message sendPlus;
    private Message sendMinus;
    private Status status = Status.UNKNOWN;
    private int phase;
    private int replies = 0;
    public final BlockingQueue<Message> inbox = new LinkedBlockingQueue<>();
    @Setter
    private HSThread leftNeighbor;
    @Setter
    private HSThread rightNeighbor;

    public HSThread(int threadId) {
        this.threadId = threadId;
        this.sendPlus = new Message(threadId, Flag.OUT, 1);
        this.sendMinus = new Message(threadId, Flag.OUT, 1);
        this.phase = 0;
    }

    private void startPhase() {
        int hopCount = (int) Math.pow(2, phase);
        replies = 0;
        System.out.println("Thread " + threadId + " starting phase " + phase + " (sending outbound message " + hopCount + " hops out)");
        sendPlus = new Message(threadId, Flag.OUT, hopCount);
        sendMinus = new Message(threadId, Flag.OUT, hopCount);
        sendRight(sendPlus);
        sendLeft(sendMinus);
    }

    private void trans() {
        sendPlus = null;
        sendMinus = null;

//        Message m = inbox.take();
        Message m = sendMinus;


    }

    private void sendLeft(Message msg) {
        msg.from(Direction.RIGHT);
        leftNeighbor.inbox.add(msg);
    }

    private void sendRight(Message msg) {
        msg.from(Direction.LEFT);
        rightNeighbor.inbox.add(msg);
    }

    @Override
    public void run() {
        startPhase();

        try {
            while (true) {
                Thread.sleep(1000);

                Message m = inbox.take();

                if (m.flag() == Flag.ELECTED) {
                    if (m.id() != this.threadId) {
                        System.out.println("Thread " + threadId + " recognizes and bows to leader " + m.id());
                        if (m.from() == Direction.LEFT) sendRight(m);
                        else sendLeft(m);
                    }
                    break;
                }

                int v = m.id();
                int h = m.hopCount();

                if (m.id() == threadId && m.flag() == Flag.IN && h == 1) {
                    replies++;
                    if (replies == 2) {
                        phase++;
                        startPhase();
                    }
                } else if (m.from() == Direction.LEFT) {
                    if (m.flag() == Flag.OUT) {
                        if (v > threadId && h > 1) {
                            sendPlus = new Message(v, Flag.OUT, h - 1);
                            sendRight(sendPlus);
                        } else if (v > threadId && h == 1) {
                            sendMinus = new Message(v, Flag.IN, 1);
                            sendLeft(sendMinus);
                        } else if (v == threadId) {
                            System.out.println("\n*** Thread " + threadId + " IS THE LEADER! ***\n");
                            sendLeft(new Message(threadId, Flag.ELECTED,0));
                            break;
                        }
                    } else if (m.flag() == Flag.IN && v != threadId) {
                        sendPlus = new Message(v, Flag.IN, 1);
                        sendRight(sendPlus);
                    }
                } else if (m.from() == Direction.RIGHT) {
                    if (m.flag() == Flag.OUT) {
                        if (v > threadId && h > 1) {
                            sendMinus = new Message(v, Flag.OUT, h - 1);
                            sendLeft(sendMinus);
                        } else if (v > threadId && h == 1) {
                            sendPlus = new Message(v, Flag.IN, 1);
                            sendRight(sendPlus);
                        } else if (v == threadId) {
                            System.out.println("\n*** Thread " + threadId + " IS THE LEADER! ***\n");
                            sendLeft(new Message(threadId, Flag.ELECTED,0));
                            break;
                        }
                    } else if (m.flag() == Flag.IN && v != threadId) {
                        sendMinus = new Message(v, Flag.IN, 1);
                        sendLeft(sendMinus);
                    }
                }

//                if (m.type() == Type.PROBE)

            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Thread " + threadId + " interrupted.");
        }
    }
}
