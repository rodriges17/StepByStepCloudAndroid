(() => {
  if(!window.AndroidPlatform)return;
  window.stepNativePlayer={insets(values){for(const side of ['top','left','right','bottom'])document.documentElement.style.setProperty(`--player-safe-${side}`,`${Math.max(0,Number(values[side])||0)}px`);},setFullscreen(enabled){AndroidPlatform.fullscreen(enabled);},reset(){AndroidPlatform.fullscreen(false);AndroidPlatform.rotate(false);}};
  addEventListener('DOMContentLoaded',()=>{
    for(const [selector,variable] of [['.overview > .heading','--brand-header-height'],['.page-intro','--overview-intro-height'],['.overview-filters','--overview-filters-height']]){
      const row=document.querySelector(selector);if(!row)continue;
      const measure=()=>document.documentElement.style.setProperty(variable,`${row.getBoundingClientRect().height}px`);
      new ResizeObserver(measure).observe(row);measure();
    }
    const root = document.documentElement;
    const player = document.getElementById('playerScreen');
    const screens = [...document.querySelectorAll('dialog.screen-dialog'), player];
    const opaqueRgb = element => {
      const channels = element && getComputedStyle(element).backgroundColor.match(/^rgb\((\d+), (\d+), (\d+)\)$/);
      return channels ? (Number(channels[1]) << 16) | (Number(channels[2]) << 8) | Number(channels[3]) : null;
    };
    const syncSystemBars = () => {
      const screen = screens.find(screen => screen.open) ?? (player.hidden ? null : player);
      const background = opaqueRgb(screen) ?? opaqueRgb(root);
      const header = screen
        ? screen.querySelector('.heading, .screen-header')
        : document.querySelector('.overview > .heading');
      const footer = screen === player
        ? player.querySelector('.player-bottom')
        : (screen ?? document).querySelector('.bottom-nav') ?? screen?.querySelector('.save-footer');
      const status = opaqueRgb(header) ?? background;
      const navigation = opaqueRgb(footer) ?? background;
      if (status !== null && navigation !== null) AndroidPlatform.systemBarColors?.(status, navigation);
    };
    const systemBarObserver = new MutationObserver(syncSystemBars);
    systemBarObserver.observe(root, { attributes: true, attributeFilter: ['data-theme'] });
    for (const screen of screens) {
      systemBarObserver.observe(screen, { attributes: true, attributeFilter: ['open', 'hidden', 'class'] });
    }
    syncSystemBars();

    document.documentElement.dataset.offlineStatus='ready';
    const version=typeof AndroidPlatform.versionName==='function'?AndroidPlatform.versionName():'';
    document.getElementById('appVersion').textContent=`Step by Step · Android${version?' '+version:''}`;
    document.querySelector('#persistStorage').hidden=true;
    document.addEventListener('click',event=>{
      if(event.target.closest('#rotatePlayer')){const b=document.getElementById('rotatePlayer');AndroidPlatform.rotate(b.getAttribute('aria-pressed')!=='true');}
    },true);
    const refreshWake=()=>AndroidPlatform.keepAwake([...document.querySelectorAll('video')].some(v=>!v.paused));
    document.addEventListener('play',refreshWake,true);document.addEventListener('pause',refreshWake,true);document.addEventListener('ended',refreshWake,true);
    addEventListener('nativepause',()=>{document.querySelectorAll('video').forEach(v=>v.pause());AndroidPlatform.keepAwake(false);});
  });
})();
