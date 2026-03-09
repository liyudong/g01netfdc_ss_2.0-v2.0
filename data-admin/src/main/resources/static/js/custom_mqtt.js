// 定义客户端
let mqttClient,
    mqttoption,
    mqttserverPath,
    mqttport,
    username,
    password;

function getMqttsocketconfig() {
    $.ajax({
        type: "post",
        url: "/system/gsn/mqttsocketconfig",
        // data: {file_path: filepath},
        // json: 'callback',
        success: function (json) {
            // console.log(json);
            mqttserverPath = json.data["mqtt_ip"];
            mqttport = json.data["mqtt_port"];
            username = json.data["mqtt_username"];
            password = json.data["mqtt_password"];
            //客户端选项
            // 生成的唯一标识,且Client ID 长度不能超过23个字符
            // var uuid = moment().format("YYYYMMDDHHmmssSSS") + Math.random().toString(36).substr(2, 8);
            let uuid = new Date().getTime()  + Math.random().toString(36).substring(2, 8);
            // console.log(uuid);
            // console.log(uuid.substr(17));
            mqttoption = {
                // 配置本地mqtt参数
                "ServerUri": mqttserverPath,
                "ServerPort": mqttport,
                "UserName": username,
                "Password": password,
                // "ClientId": mqttserverPath + "_web-client_" + Math.random().toString(16).substr(2, 8),
                "ClientId":  'JBTW_'+uuid,
                "TimeOut": 30 * 1000,
                "KeepAlive": 100,
                "CleanSession": true,
                "SSL": false,
                "reconnect": true
            }

            // console.log(window.location);
            // 连接mqtt信息；
            mqttConnector();
        }
    });
}


// 连接MQTT服务器
function mqttConnector() {
    let optionsM = {
        clean: mqttoption.CleanSession,
        connectTimeout: mqttoption.TimeOut,
        clientId: mqttoption.ClientId,
        username: mqttoption.UserName,
        password: mqttoption.Password,
    };
    // console.log(optionsM)
    let connectUrl = 'ws://' + mqttoption.ServerUri + ':' + mqttoption.ServerPort + '/mqtt'
    mqttClient = mqtt.connect(connectUrl, optionsM)
    registerEvent();
}

// 注册监听事件。
function registerEvent() {
    mqttClient.on('connect', () => {
        console.log('MQTT已连接');
        // for (let topic of topicArr) {
        subscribe(topicArr);
        // }
    })

    mqttClient.on('reconnect', () => {
        console.log('MQTT lost conn, 自动重连')
    })
    mqttClient.on('error', () => {
        console.log('MQTT error , 客户端无法连接或发生解析错误')
    })
}

// 监听单条message
let current_show_topic = "";//保存当前正在显示的topic，过滤其它topic
function registerMessage(topic) {
    current_show_topic = topic;
    mqttClient.on('message', (topicstr, msg, packet) => {
        // onMessageArrived(JSON.parse(msg.toString()))
        // console.log(JSON.parse(msg.toString()));
        // console.log(topicstr);
        if (topicstr === current_show_topic) {
            initFanEchatrData(JSON.parse(msg.toString()));
        }
        //可添加多个topic判断 todo
    })
}

// 检查当前在线状态并更新地图
function diduPointUpdate(stateArr, topicstr) {
    // console.log(topicstr + "==============" + stateArr[topicstr].interval + "============" + stateArr[topicstr].state);
    // 等于0时证明离线了
    if (stateArr[topicstr].state === 0) {
        for (let i = 0; i < mapData.length; i++) {
            if (mapData[i].mqtt_topic === topicstr) {
                mapData[i].state = 0;
                // 如果掉线更新标识flag，以便上线后及时更新地图标记为绿色
                if (initFlag.indexOf(topicstr) < 0) {
                    initFlag += topicstr;
                }

            }
        }
        // 更新地图标记
        addMakersList(map, mapData, 0);
    }
    // 等于1的情况下就证明上线了
    if (stateArr[topicstr].state === 1) {
        for (let i = 0; i < mapData.length; i++) {
            if (mapData[i].mqtt_topic === topicstr) {
                mapData[i].state = 1;
            }
        }
        // 更新地图标记
        addMakersList(map, mapData, 0);
    }
}

//标识首次收到消息的所有topic
let initFlag, stateArr = new Map();

// 批量监听mqtt的topic
function subTopicArrAndSetinterval(topicArr) {
    // stateArr = Array(topicArr.length).fill(0).map((v,i,topicArr) => (topicArr[i], {'state': 0, 'interval': 0}));
    initFlag = topicArr.toString();

    for (let i = 0; i < topicArr.length; i++) {
        let index = setInterval(function () {
            // 检查当前在线状态并更新地图
            diduPointUpdate(stateArr, topicArr[i]);
            stateArr[topicArr[i]].state = 0;
        }, 60 * 1000);
        stateArr[topicArr[i]] = {'state': 0, 'interval': index};

    }
// console.log(stateArr);
    mqttClient.on('message', (topicstr, msg, packet) => {
        // console.log(JSON.parse(msg.toString()));
        // console.log("接收消息:" + topicstr);
        // console.log(topicstr + "的状态" + stateArr[top].state)
        stateArr[topicstr].state = 1;

        if (initFlag.indexOf(topicstr) >= 0) {
            // console.log("首次收到消息" + topicstr + " | " + initFlag);
            diduPointUpdate(stateArr, topicstr);
            initFlag = initFlag.replace(topicstr, "");
        }
    });


}


function subscribe(topic) {
    if (mqttClient != null && mqttClient.connected) {
        mqttClient.subscribe(topic, (err) => {
            if (!err) {
                console.log('主题:[', topic, ']订阅成功!')
            }
        })
    }
}

function unsubscribe(topic) {
    if (mqttClient != null && mqttClient.connected) {
        mqttClient.unsubscribe(topic, {}, (err) => {
            if (!err) {
                console.log('主题:[', topic, ']取消订阅成功!')
            }
        })
    }
}

function closeMqttConn() {
    if (mqttClient != null && mqttClient.connected) {
        mqttClient.end(true, (err) => {
            if (!err) {
                console.log('主动关闭MQTT连接')
            }
        })
    }
}

window.onbeforeunload = function () {
    let n = window.event.screenX - window.screenLeft;

    let b = n > document.documentElement.scrollWidth - 20;

    if (b && window.event.clientY < 0 || window.event.altKey) {  //页面关闭
        closeMqttConn();
        unsubscribe(topicArr);
        map.destroy();
        console.log("页面关闭");
    } else {
        // 页面刷新
        // closeMqttConn();
        unsubscribe(topicArr);
        map.destroy();
        console.log("页面刷新");
    }

}