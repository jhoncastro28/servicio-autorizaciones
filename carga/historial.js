import http from 'k6/http';
import { check } from 'k6';

const URL = __ENV.URL || 'http://host.docker.internal:8080';
const PARAMETROS = { headers: { Authorization: `Bearer ${__ENV.TOKEN_CLINICA}` } };

function carga(funcion, porSegundo, inicio, duracion) {
  return {
    executor: 'constant-arrival-rate',
    exec: funcion,
    rate: porSegundo,
    timeUnit: '1s',
    startTime: inicio,
    duration: duracion,
    preAllocatedVUs: 50,
  };
}

export const options = {
  scenarios: {
    // Sin este tramo se mediría el arranque de Java, no el servicio
    calentamiento: carga('afiliadoComun', 50, '0s', '40s'),
    comun: carga('afiliadoComun', 45, '40s', '40s'),
    grande: carga('afiliadoGrande', 5, '40s', '40s'),
  },
  thresholds: {
    'http_req_duration{scenario:comun}': ['p(95)<300'],
    'http_req_duration{scenario:grande}': ['p(95)<300'],
    checks: ['rate==1'],
    dropped_iterations: ['count==0'],
  },
  summaryTrendStats: ['med', 'p(95)', 'p(99)', 'max'],
};

function consultar(afiliado, pagina, tamano) {
  const respuesta = http.get(
    `${URL}/v1/afiliados/${afiliado}/autorizaciones?pagina=${pagina}&tamano=${tamano}`, PARAMETROS);
  check(respuesta, {
    'responde 200 con datos': (r) => r.status === 200 && r.json('autorizaciones').length > 0,
  });
}

export function afiliadoComun() {
  consultar(`CARGA-${1 + Math.floor(Math.random() * 100000)}`, 0, 20);
}

export function afiliadoGrande() {
  consultar('CARGA-0', Math.floor(Math.random() * 50), 100);
}
