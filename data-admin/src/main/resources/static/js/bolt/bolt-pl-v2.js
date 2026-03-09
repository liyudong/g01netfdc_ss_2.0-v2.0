/**
 * 当前js函数不考虑螺栓数量变化，加入变化后，请重新打开页面
 * @type {*|jQuery|HTMLElement}
 */
//定义四种颜色
const resourceMap = new Map();
resourceMap.set('boltg', PIXI.Texture.from('/img/bolt/boltrun.png'));
resourceMap.set('boltr', PIXI.Texture.from('/img/bolt/boltrunr.png'));
resourceMap.set('bolty', PIXI.Texture.from('/img/bolt/boltruny.png'));
resourceMap.set('bolt', PIXI.Texture.from('/img/bolt/boltrung.png'));
const  resourceFilterMap = new Map();

// 获取画布渲染元素
let element = $(".rtop")
let elwidth = element.width() //宽
let elheight = element.height() //高
// 创建一个Pixi应用对象
let app = new PIXI.Application({
    width: elwidth, // 应用宽度
    height: elheight, // 应用高度
    antialias: true, // 抗锯齿效果
    transparent: true, // 背景不透明
    resolution: 1 // 分辨率

});
// 将Pixi应用对象添加到HTML文档中
document.querySelector('.rtop').appendChild(app.view);

let viewport = null;

viewport = new pixi_viewport.Viewport({
    // 交互区域的宽高
    screenWidth: document.body.scrollWidth,
    screenHeight: document.body.scrollHeight,
    worldWidth: elwidth,
    worldHeight: elheight,
    events: app.renderer.events,
    // 开启交互功能
    interaction: app.renderer.plugins.interaction,
})
viewport
    .drag()
    .pinch()
    .wheel()
    .decelerate()
    .clampZoom({
        minWidth: elwidth / 8,   // 最小缩放宽度
        minHeight: elheight / 8,  // 最小缩放高度
        maxWidth: elwidth * 2,
        maxHeight: elheight * 2
    })

app.stage.addChild(viewport);
function removeAllSprite(){
    viewport.removeChildren();
}
/**
 * 第一次初始化
 * @param data
 */
function initBolt(data){


    let centerX = app.renderer.width / 2;
    let centerY = app.renderer.height / 2;
    // 圆环半径，画布高度一半的80%
    let radius = centerY * 0.8;

    let numOfSprites = data.length;

    // 单位变化量
    let angleIncrement = (2 * Math.PI) / numOfSprites;
    // 比例系数
    let spriteR = 20.84
    // 螺栓半径缩放比例
    let circumference = 2 * Math.PI * radius;  // 法兰盘周长
    // 螺栓数量
    let radius_a = circumference / (2 * Math.PI * numOfSprites);
    let scale_n = radius_a / spriteR

    if(numOfSprites ==1){
        scale_n = scale_n/4

    }
    else if(numOfSprites<4){
        scale_n = scale_n/4

    }else if(4<=numOfSprites&&numOfSprites<8){
        scale_n = scale_n/2

    }


    // 循环创建 Sprite 并排列成圆环
    for (let i = 0; i < numOfSprites; i++) {

        let angle = i * angleIncrement; // 当前 Sprite 的角度
        // 根据角度计算 Sprite 的坐标
        let x = centerX + radius * Math.cos(angle);
        let y = centerY + radius * Math.sin(angle);
        if(numOfSprites===1){
            x = centerX
            y = centerY
        }
        // 创建 Sprite 对象并设置位置
        let sprite = new PIXI.Sprite(  resourceMap.get(data[i].bcolor));


        sprite.anchor.set(0.5);
        sprite.x = x;
        sprite.y = y;
        sprite.interactive = true;
        sprite.buttonMode = true;
        // 螺栓参数 data
        sprite.customData = data[i]
        sprite.on('click', onSpriteClick)
        // sprite.scale.set(0.08)
        sprite.scale.set(scale_n * 0.9)
        sprite.filters = LightFilter(data[i].bcolor);
        sprite.exaColor=data[i].bcolor

        sprite.id=data[i].id
        app.stage.addChild(sprite);
        viewport.addChild(sprite)

        if (i <= data.length - 1) {
            let text = new PIXI.Text(data[i].name + '号', {
                // const text = new PIXI.Text(i+'号', {
                fontFamily: 'Arial',
                fontSize: 26,
                fill: '#ffffff',
                align: 'center'
            })
            text.scale.set(scale_n * 0.9)
            text.x = sprite.x;
            text.y = sprite.y;
            text.anchor.set(0.5);
            app.stage.addChild(text);
            viewport.addChild(text)
        } else {
            let text = new PIXI.Text(i + 1 + '号', {
                fontFamily: 'Arial',
                fontSize: 26,
                fill: '#ffffff',
                align: 'center'
            })
            text.scale.set(scale_n * 0.9)
            text.x = sprite.x;
            text.y = sprite.y;
            text.anchor.set(0.5);
            app.stage.addChild(text);
            viewport.addChild(text)
        }
    }
}

/**
 * 动态修改颜色和属性
 * @param data
 */
function updateBolt(data){
    if (!viewport || viewport.children.length === 0) {
        return
    }
    data.forEach(item => {
        let sprites = viewport.children;
        const sprite = sprites.find(sprite => sprite.id === item.id);
        if(sprite){
            sprite.filters = LightFilter(item.bcolor);
            sprite.customData = item
            sprite.texture = resourceMap.get(item.bcolor)
        }

    });

}

/**
 *
 * @param color
 * @returns {*[]}
 * @constructor
 */
function LightFilter(color) {

    let lightcolor = '0x22c32e'
    switch (color) {
        case 'boltg':
            lightcolor = '0x22c32e';
            break;
        case 'boltr':
            lightcolor = '0xff0000';
            break;
        case 'bolty':
            lightcolor = '0xffff00';
            break;
        case 'bolt':
            lightcolor = '0x808080';
            break;
        default:
            break;
    }
    if(resourceFilterMap.get(lightcolor)!=null){
        let filterObj =    resourceFilterMap.get(lightcolor)
        return [filterObj.outlineFilter, filterObj.glowFilter1];
    }
    // // 创建一个边缘线条滤镜
    let outlineFilter = new PIXI.filters.OutlineFilter(1, lightcolor); // 参数为线条宽度和颜色
    // // 创建一个外发光滤镜
    let glowFilter1 = new PIXI.filters.GlowFilter({
        // color: 0xdce5d7,
        color: lightcolor,
        innerStrength: 0.5,
        outerStrength: 2,
        alpha: 0.5
    });
    let filterObj = {};
    filterObj.outlineFilter = outlineFilter;
    filterObj.glowFilter1 = glowFilter1;
    resourceFilterMap.set(lightcolor,filterObj);
    return [outlineFilter, glowFilter1];
}


// 启动闪烁动画
function startBlinkAnimation(sprite, filters) {
    let isBlinking = false;

    function update() {
        if (isBlinking) {
            // 切换滤镜的 outerStrength 属性
            filters.forEach(filter => {
                filter.outerStrength = isBlinking ? 2 : 0;
            });
        }

        requestAnimationFrame(update);
    }

    update();

    // 点击精灵时触发闪烁效果
    sprite.interactive = true;
    sprite.on('click', () => {
        isBlinking = !isBlinking;
    });
}

// 遍历精灵数组，为每个精灵启动闪烁效果




// setInterval(() => {
//     let sprites = viewport.children;
//     sprites.forEach(sprite => {
//         if(sprite.filters ){
//             const filters = LightFilter(sprite.customData.bcolor);
//             sprite.filters = filters;
//             startBlinkAnimation(sprite, filters);
//         }
//
//     });
// },1500)

