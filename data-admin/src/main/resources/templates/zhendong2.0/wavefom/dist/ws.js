var webSocket;
connectWebSocket('ws://192.168.1.10:8092/websocket/message');

function connectWebSocket(url) {
  // webSocket = new WebSocket('ws://example.com');
  webSocket = new WebSocket(url);

  // 监听 WebSocket 连接打开事件
  webSocket.onopen = function(event) {
    console.log('WebSocket 连接已打开');
  };

  // 监听 WebSocket 接收到消息事件
  webSocket.onmessage = function(event) {
    console.log('接收到消息：', event.data);
  };

  // 监听 WebSocket 连接关闭事件
  webSocket.onclose = function(event) {
    console.log('WebSocket 连接已关闭');

    // 断线后尝试重新连接
    reconnectWebSocket();
  };
}
var maxReconnectAttempts = 3; // 最大重连次数
var currentReconnectAttempts = 0; // 当前重连次数

function reconnectWebSocket() {
  if (currentReconnectAttempts < maxReconnectAttempts) {
    currentReconnectAttempts++;
    console.log('尝试重新连接 WebSocket，第 ' + currentReconnectAttempts + ' 次重连');
    // 延迟一段时间后重新连接
    setTimeout(function() {
      connectWebSocket();
    }, 2000); // 2秒后重连
  } else {
    console.log('达到最大重连次数，停止重连');
  }
}
