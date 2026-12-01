const fs = require('fs');
const { initializeTestEnvironment, assertSucceeds, assertFails } = require('@firebase/rules-unit-testing');
const { ref, get, set, update, remove } = require('firebase/database');

const REGLAS = process.argv[2];

const empleado = (uid, extra = {}) => ({
  id: 'e1', uid, nombre: 'Ana', apellido: 'Rivera', puesto: 'Analista', departamento: 'Ventas',
  correo: 'ana@empresa.hn', telefono: '9999-0000', salario: 20000, fechaIngreso: '2024-01-10', ...extra,
});

(async () => {
  const env = await initializeTestEnvironment({
    projectId: 'demo-empleados',
    database: { rules: fs.readFileSync(REGLAS, 'utf8'), host: '127.0.0.1', port: 9000 },
  });
  const anon = env.unauthenticatedContext().database();
  const ana = env.authenticatedContext('uidAna').database();
  const luis = env.authenticatedContext('uidLuis').database();
  const casos = [];
  const caso = async (nombre, esperado, p) => {
    try { await (esperado ? assertSucceeds(p) : assertFails(p)); casos.push(['OK ', nombre]); }
    catch (e) { casos.push(['MAL', nombre + ' -> ' + e.message]); }
  };

  await caso('Leer empleados con sesion (permitido)', true, get(ref(ana, 'empleados')));
  await caso('Leer empleados sin sesion (denegado)', false, get(ref(anon, 'empleados')));
  await caso('Leer la raiz (denegado)', false, get(ref(ana, '/')));
  await caso('Escribir en la raiz (denegado)', false, set(ref(ana, 'otro'), 1));
  await caso('Crear empleado propio (permitido)', true, set(ref(ana, 'empleados/e1'), empleado('uidAna')));
  await caso('Crear empleado sin sesion (denegado)', false, set(ref(anon, 'empleados/e2'), empleado('uidAna', { id: 'e2' })));
  await caso('Crear empleado con uid de otro (denegado)', false, set(ref(luis, 'empleados/e3'), empleado('uidAna', { id: 'e3' })));
  await caso('Dueno modifica su empleado (permitido)', true, update(ref(ana, 'empleados/e1'), { salario: 25000 }));
  await caso('Otro usuario modifica el empleado (denegado)', false, update(ref(luis, 'empleados/e1'), { salario: 1 }));
  await caso('Dueno cambia el uid a otro (denegado)', false, update(ref(ana, 'empleados/e1'), { uid: 'uidLuis' }));
  await caso('Nombre vacio (denegado)', false, update(ref(ana, 'empleados/e1'), { nombre: '' }));
  await caso('Nombre de 61 caracteres (denegado)', false, update(ref(ana, 'empleados/e1'), { nombre: 'x'.repeat(61) }));
  await caso('Nombre de 60 caracteres (permitido)', true, update(ref(ana, 'empleados/e1'), { nombre: 'x'.repeat(60) }));
  await caso('Correo invalido (denegado)', false, update(ref(ana, 'empleados/e1'), { correo: 'ana-empresa' }));
  await caso('Correo valido (permitido)', true, update(ref(ana, 'empleados/e1'), { correo: 'ana.r@empresa.hn' }));
  await caso('Salario cero (denegado)', false, update(ref(ana, 'empleados/e1'), { salario: 0 }));
  await caso('Salario como texto (denegado)', false, update(ref(ana, 'empleados/e1'), { salario: '20000' }));
  await caso('Fecha con formato malo (denegado)', false, update(ref(ana, 'empleados/e1'), { fechaIngreso: '10/01/2024' }));
  await caso('Campo extra (denegado)', false, update(ref(ana, 'empleados/e1'), { hackeo: true }));
  await caso('Otro usuario elimina el empleado (denegado)', false, remove(ref(luis, 'empleados/e1')));
  await caso('Dueno elimina su empleado (permitido)', true, remove(ref(ana, 'empleados/e1')));
  await caso('Guardar mi token FCM (permitido)', true, update(ref(ana, 'usuarios/uidAna'), { tokenFcm: 'abc', actualizado: Date.now() - 1000 }));
  await caso('Guardar token en usuario ajeno (denegado)', false, update(ref(luis, 'usuarios/uidAna'), { tokenFcm: 'xyz' }));
  await caso('Leer mi nodo de usuario (permitido)', true, get(ref(ana, 'usuarios/uidAna')));
  await caso('Leer usuario ajeno (denegado)', false, get(ref(luis, 'usuarios/uidAna')));

  await env.cleanup();
  for (const [r, n] of casos) console.log(r, n);
  const malos = casos.filter(c => c[0] === 'MAL').length;
  console.log(`\n${casos.length - malos}/${casos.length} casos correctos`);
  process.exit(malos ? 1 : 0);
})().catch(e => { console.error(e); process.exit(2); });
