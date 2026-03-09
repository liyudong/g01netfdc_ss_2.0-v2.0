// 齿轮数组
var boltlist = document.querySelectorAll('.Bolt')
// 松动角度数组
var rotList = document.querySelectorAll('.rEtop .c')
// console.log(boltlist)
function getlist() {
  $.ajax({
    // http://127.0.0.1:4523/m1/1630130-0-default/bolt/getlist
    url: 'http://127.0.0.1:8088/guohua/bolt/getList',

  })
}
getlist()
setInterval(function () {
  getlist()
}
  , 5000)
