import { Client, type IMessage, type StompSubscription } from "@stomp/stompjs";
import type { MessageItem } from "@/types/types";

export type ConnectionState = "connected" | "connecting" | "disconnected";

export class TopicWebSocketService {
  private client: Client | null = null;
  private subscription: StompSubscription | null = null;

  private buildBrokerUrl(): string {
    const customWsUrl = import.meta.env.VITE_WS_URL;
    if (customWsUrl) {
      return customWsUrl;
    }
    const protocol = window.location.protocol === "https:" ? "wss:" : "ws:";
    return `${protocol}//${window.location.host}/api/ws`;
  }

  connect(
    topicId: string,
    token: string,
    onMessage: (message: MessageItem) => void,
    onStateChange: (state: ConnectionState) => void
  ): void {
    this.disconnect();
    onStateChange("connecting");

    const client = new Client({
      brokerURL: this.buildBrokerUrl(),
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      reconnectDelay: 3000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        onStateChange("connected");
        this.subscription?.unsubscribe();
        this.subscription = client.subscribe(
          `/api/ws/messages/${topicId}`,
          (frame: IMessage) => {
            try {
              const parsed = JSON.parse(frame.body) as MessageItem;
              onMessage(parsed);
            } catch (err) {
              console.error("Failed to parse WebSocket message:", err);
            }
          }
        );
      },
      onDisconnect: () => {
        onStateChange("disconnected");
      },
      onWebSocketClose: () => {
        if (this.client === client) {
          onStateChange("connecting");
        }
      },
      onStompError: (frame) => {
        console.error("STOMP broker error:", frame.headers["message"]);
        onStateChange("disconnected");
      },
    });

    this.client = client;
    client.activate();
  }

  disconnect(): void {
    this.subscription?.unsubscribe();
    this.subscription = null;
    if (this.client) {
      const active = this.client;
      this.client = null;
      void active.deactivate();
    }
  }
}

export const topicWsService = new TopicWebSocketService();
