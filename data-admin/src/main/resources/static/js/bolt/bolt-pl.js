
var channel
var lineOption = {
  title: {
    text: '峰值',
    left: '1%',
    textStyle: {
      color: '#3e70b0',
      fontWeight: 'normal'
    }
  },
  tooltip: {
    trigger: 'axis'
  },
  grid: {
    left: '5%',
    right: '10%',
    bottom: '27%'
  },
  xAxis: {
    data: [],
    axisLabel: {
      textStyle: {
        fontSize: '100%',
        color: '#3e70b0',
      },
      rotate: 40
    },
  },
  yAxis: {
    axisLabel: {
      textStyle: {
        fontSize: '18',
        color: '#3e70b0',
      }
    },
  },
  toolbox: {
    right: 10,
    iconStyle: {
      color: 'red',
      borderColor: 'red',
      borderWidth: '1'
    },
    itemSize: 20,
    feature: {
      dataZoom: {
        yAxisIndex: 'none'
      },
      dataView: {
        readOnly: false
      },
      magicType: {
        type: ["line", "bar"]
      },
      restore: {},
      saveAsImage: {}
    }
  },
  dataZoom: [
    {
      startValue: '2014-06-01'
    },
    {
      type: 'slider',
      // type:'slider',
      textStyle: {
        color: "#3e70b0"
      }
    }
  ],
  visualMap: {
    top: 50,
    right: 10,
    textStyle: {
      fontSize: '20',
      color: '#3e70b0'
    },
    pieces: [
      {
        gt: 0,
        lte: 5,
        color: '#93CE07'
      },
      {
        gt: 5,
        lte: 40,
        color: '#FBDB0F'
      },
      {
        gt: 40,
        color: '#FD0100'
      }
    ],
    outOfRange: {
      color: '#999'
    }
  },
  series: {
    name: '峰值',
    type: 'line',
    data: []
  }
}
//页面淡入效果
$(".animsition").animsition({
  inClass: 'fade-in',
  outClass: 'fade-out',
  inDuration: 300,
  outDuration: 1000,
  // e.g. linkElement   :   'a:not([target="_blank"]):not([href^=#])'
  loading: false,
  loadingParentElement: 'body', //animsition wrapper element
  loadingClass: 'animsition-loading',
  unSupportCss: ['animation-duration',
    '-webkit-animation-duration',
    '-o-animation-duration'
  ],

  overlay: false,

  overlayClass: 'animsition-overlay-slide',
  overlayParentElement: 'body'
});
document.onreadystatechange = subSomething;
function subSomething() {
  // if (document.readyState == "complete") {
  $('#loader').hide();
  // }
}
//顶部时间
function getTime() {
  var myDate = new Date();
  var myYear = myDate.getFullYear(); //获取完整的年份(4位,1970-????)
  var myMonth = myDate.getMonth() + 1; //获取当前月份(0-11,0代表1月)
  var myToday = myDate.getDate(); //获取当前日(1-31)
  var myDay = myDate.getDay(); //获取当前星期X(0-6,0代表星期天)
  var myHour = myDate.getHours(); //获取当前小时数(0-23)
  var myMinute = myDate.getMinutes(); //获取当前分钟数(0-59)
  var mySecond = myDate.getSeconds(); //获取当前秒数(0-59)
  var week = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];
  var nowTime;

  nowTime = myYear + '-' + fillZero(myMonth) + '-' + fillZero(myToday) + '&nbsp;&nbsp;' + week[myDay] + '&nbsp;&nbsp;' + fillZero(myHour) + ':' + fillZero(myMinute) + ':' + fillZero(mySecond);
  $('.topTime').html(nowTime);
};
function fillZero(str) {
  var realNum;
  if (str < 10) {
    realNum = '0' + str;
  } else {
    realNum = str;
  }
  return realNum;
}
setInterval(getTime, 1000);
var summaryLine;
function setSummary(num) {
  //弹出框调用ECharts折线图
  summaryLine = echarts.init(document.getElementById('summaryLine'), 'dark');

  channel = num
  var startTime = ''
  var endTime = ''
  $.post(ctx1 + 'guohua/bolt/getBoltListByTime',
    {
      channel,
      deviceName: deviceName,
      deviceCode,
      // deviceName,
      startTime,
      endTime
    },
    function (data, status) {
      // alert("数据：" + data + "\n状态：" + status);
      // console.log(channel)
      lineOption.series.data = data.data.peak,
        lineOption.xAxis.data = data.data.time
      summaryLine.setOption(lineOption);
    });

}
$('.popupClose').on('click', function () {
  $('.popupClose').css('display', 'none');
  $('.summary').hide();
  summaryLine.clear();
  $('.popup').animate({ width: '3px' }, 400, function () {
    $('.popup').animate({ height: 0 }, 400);
  });
  setTimeout(summaryHide, 800);
});

function summaryShow(num) {
  $('.popupClose').css('display', 'block');
  $('.summary').show();
  setSummary(num);
};

function summaryHide() {
  console.log("popup")
  $('.filterbg').hide();
  $('.popup').hide();
  $('.popup').width(0);
  $(".startTimeInp").val("")
  $(".endTimeInp").val("")
};

$(window).resize(function () {
  try {
    summaryPie1.resize();
    summaryPie2.resize();
    summaryPie3.resize();
    summaryBar.resize();
    summaryLine.resize();
  } catch (err) {
    return false;
  }
});

$("#chl_search_btn").click(function () {
  var first = $(".startTimeInp").val()
  var scend = $(".endTimeInp").val()
  let startTime = first.replace(/-/g, '/').replace(/T/, ' ')
  let endTime = scend.replace(/-/g, '/').replace(/T/, ' ')
  // console.log(startTime, endTime);
  // console.log(channel);
  $.post(ctx1 + 'guohua/bolt/getBoltListByTime',
    {
      channel,
      deviceName: deviceName,
      deviceCode,
      startTime,
      endTime
    },
    function (result, status) {
      // alert("数据：" + data + "\n状态：" + status);
      // console.log(startTime, endTime)
      if (result.data.peak === undefined) {
        top.layer.msg("该时间段内数据为空！请重新选择时间范围。", {
          icon: $.modal.icon(modal_status.FAIL),
          time: 3000,
          shift: 5
        });
        return;
      }
      // console.log(result)
      lineOption.series.data = result.data.peak,
        lineOption.xAxis.data = result.data.time
      // console.log(lineOption)
      summaryLine.setOption(lineOption);
    });
})
function summaryShow(num) {
  $('.popupClose').css('display', 'block');
  $('.summary').show();
  setSummary(num);
};
function setSummary(num) {
  //弹出框调用ECharts折线图
  summaryLine = echarts.init(document.getElementById('summaryLine'), 'dark');

  channel = num
  var startTime = ''
  var endTime = ''
  $.post(ctx1 + 'guohua/bolt/getBoltListByTime',
    {
      channel,
      deviceName: deviceName,
      deviceCode,
      startTime,
      endTime
    },
    function (data, status) {
      // alert("数据：" + data + "\n状态：" + status);
      // console.log(channel)
      lineOption.series.data = data.data.peak,
        lineOption.xAxis.data = data.data.time
      summaryLine.setOption(lineOption);
    });

}
// let apparr = []
//
//
//
// // 获取画布渲染元素
// let element = $(".rtop")
// let elwidth = element.width() //宽
// let elheight = element.height() //高
// // 创建一个Pixi应用对象
// let app = new PIXI.Application({
//   width: elwidth, // 应用宽度
//   height: elheight, // 应用高度
//   antialias: true, // 抗锯齿效果
//   transparent: true, // 背景不透明
//   resolution: 1, // 分辨率
//   // backgroundColor: 0x0b1e6a
// });
// // 将Pixi应用对象添加到HTML文档中
// document.querySelector('.rtop').appendChild(app.view);
//
// let viewport = null;
//
// viewport = new pixi_viewport.Viewport({
//   // 交互区域的宽高
//   screenWidth: document.body.scrollWidth,
//   screenHeight: document.body.scrollHeight,
//   worldWidth: elwidth,
//   worldHeight: elheight,
//   events: app.renderer.events,
//   // 开启交互功能
//   interaction: app.renderer.plugins.interaction,
// })
// viewport
//     .drag()
//     .pinch()
//     .wheel()
//     .decelerate()
//     .clampZoom({
//       minWidth: elwidth / 8,   // 最小缩放宽度
//       minHeight: elheight / 8,  // 最小缩放高度
//       maxWidth: elwidth * 2,
//       maxHeight: elheight * 2
//     })
//
// app.stage.addChild(viewport);
// 光圈函数

// 螺栓法兰盘排列渲染
// function boltrender(data) {
//
//   let centerX = app.renderer.width / 2;
//   let centerY = app.renderer.height / 2;
//   // 圆环半径，画布高度一半的80%
//   let radius = centerY * 0.8;
//   //
//   let numOfSprites = data.length;
//   // const numOfSprites = 60;
//   // 单位变化量
//   let angleIncrement = (2 * Math.PI) / numOfSprites;
//   // 比例系数
//   let spriteR = 20.84
//   // 螺栓半径缩放比例
//   let circumference = 2 * Math.PI * radius;  // 法兰盘周长
//   let beadCount = numOfSprites;     // 螺栓数量
//   let radiusa = circumference / (2 * Math.PI * beadCount);
//   let scalen = radiusa / spriteR
//
//   if(numOfSprites ==1){
//     scalen = scalen/4
//     // console.log(numOfSprites)
//   }
//   else if(numOfSprites<4){
//     scalen = scalen/4
//     // console.log(numOfSprites)
//   }else if(4<=numOfSprites&&numOfSprites<8){
//     scalen = scalen/2
//     // console.log(numOfSprites)
//   }
//
//
//   // 循环创建 Sprite 并排列成圆环
//   for (let i = 0; i < numOfSprites; i++) {
//     const angle = i * angleIncrement; // 当前 Sprite 的角度
//     // 根据角度计算 Sprite 的坐标
//     let x = centerX + radius * Math.cos(angle);
//     let y = centerY + radius * Math.sin(angle);
//     if(numOfSprites==1){
//       x = centerX
//       y = centerY
//     }
//     let imgurl = '/img/bolt/boltrun.png'
//     if (i <= numOfSprites - 1) {
//       switch (data[i].bcolor) {
//         case 'boltg':
//           imgurl = '/img/bolt/boltrun.png';
//           break;
//         case 'boltr':
//           imgurl = '/img/bolt/boltrunr.png';
//           break;
//         case 'bolty':
//           imgurl = '/img/bolt/boltruny.png';
//           break;
//         case 'bolt':
//           imgurl = '/img/bolt/boltrung.png';
//           break;
//         default:
//           break;
//       }
//     }
//     // 创建 Sprite 对象并设置位置
//     let sprite = new PIXI.Sprite.from(imgurl);
//     sprite.anchor.set(0.5);
//     sprite.x = x;
//     sprite.y = y;
//     sprite.interactive = true;
//     sprite.buttonMode = true;
//     // 螺栓参数 data
//     sprite.customData = data[i]
//     sprite.on('click', onClick)
//     // sprite.scale.set(0.08)
//     sprite.scale.set(scalen * 0.9)
//     if (i <= data.length - 1) {
//      // sprite.filters = LightFilter(data[i].bcolor);
//     } else {
//      // sprite.filters = LightFilter('boltg');
//     }
//     app.stage.addChild(sprite);
//     viewport.addChild(sprite)
//     // 将 Sprite 添加到容器中
//     // container.addChild(sprite);
//     if (i <= data.length - 1) {
//       let text = new PIXI.Text(data[i].name + '号', {
//         // const text = new PIXI.Text(i+'号', {
//         fontFamily: 'Arial',
//         fontSize: 26,
//         fill: '#ffffff',
//         align: 'center'
//       })
//       text.scale.set(scalen * 0.9)
//       text.x = sprite.x;
//       text.y = sprite.y;
//       text.anchor.set(0.5);
//       app.stage.addChild(text);
//       viewport.addChild(text)
//     } else {
//       let text = new PIXI.Text(i + 1 + '号', {
//         fontFamily: 'Arial',
//         fontSize: 26,
//         fill: '#ffffff',
//         align: 'center'
//       })
//       text.scale.set(scalen * 0.9)
//       text.x = sprite.x;
//       text.y = sprite.y;
//       text.anchor.set(0.5);
//       app.stage.addChild(text);
//       viewport.addChild(text)
//     }
//   }
//   // }
//
//   // 点击事件函数
//
// }
function onSpriteClick(e) {
  console.log(e.target.customData);
  console.log(resetCode);
  lsaddr = e.target.customData.id
  lscode = resetCode
  console.log(lsaddr);
  $('.filterbg').show();
  $('.popup').show();
  $('.popup').width('82%');
  $('.popup').height('76%');
  // var id = $(".Bolt").index($(this)) + 1;
  $('#boltimg').text(`螺栓${e.target.customData.name}号走势图`)
  summaryShow(e.target.customData.id)
}

var chartrtop2 = echarts.init(document.querySelector('.rtop2'));
var options = {
  dataZoom: [{
    type: 'slider',
    yAxisIndex: 0,
    start: 70,
    end: 100
  }],
  title: {
    text: '螺栓松动角度(起始角度为0)',
    left: 'center',
    top: 10,
    textStyle: {
      fontSize: 26,
      fontWeight: 'normal',
      color: '#afdfe4'
    }
  },
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      type: 'shadow'
    }
  },
  legend: {},
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'value',
    boundaryGap: [0, 0.01],
    splitLine: {
      show: false
    }
  },
  yAxis: {
    type: 'category',
    data: [],
    axisLabel: {
      formatter: function (value) {
        return value
      }
    }
  },
  series: [
    {
      type: 'bar',
      data: [],
      // itemStyle:{
      //   color:['#FF5722','#57FF22']
      // }
    }
  ]
};
chartrtop2.setOption(options);

// 螺栓柱状图渲染
function boltBar(data) {
  data.sort(function (a, b) {
    return a.rnum - b.rnum;
  })
  let xdata = []
  let ydata = []
  console.log(data);
  data.forEach(item => {
    xdata.push(item.name + '号')
    ydata.push({
      value: item.rnum,
      itemStyle: {
        color: item.rcolor
      }
    })
  })
  chartrtop2.setOption({
    yAxis: {
      type: 'category',
      data: xdata,
      axisLabel: {
        formatter: function (value) {
          return value
        }
      }
    },
    series: [
      {
        type: 'bar',
        data: ydata,
      }
    ]
  });
}
